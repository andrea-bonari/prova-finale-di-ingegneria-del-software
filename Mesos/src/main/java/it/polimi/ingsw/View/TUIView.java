package it.polimi.ingsw.View;

import it.polimi.ingsw.Client.ClientController;
import it.polimi.ingsw.DTOs.DatabaseDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LeaderBoardDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.Exceptions.InvalidCardSelectionException;
import it.polimi.ingsw.Exceptions.NotEnoughFoodException;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Utils.InputValidator;
import it.polimi.ingsw.View.TUI.InputHandler;
import it.polimi.ingsw.View.TUI.TUIRenderer;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

/**
 * Orchestrator for the text-based user interface.<p>
 * This class is intentionally thin: it wires together {@link TUIRenderer} and
 * {@link InputHandler}, holds the shared mutable state (last game snapshot and the local player
 * reference), and implements {@link ViewInterface} by delegating to the two collaborators.<p>
 * All blocking user input is executed on a single-thread {@link ExecutorService} to avoid concurred input conflicts.
 */
public class TUIView implements ViewInterface
{
	//Shared state
	private LobbyStatusDTO lastLobbyState;
	private GameDTO lastState;
	private Player me;

	//Collaborators
	private TUIRenderer renderer;
	private InputHandler input;
	
	//Cards catalogues
	private HashMap<String, Card> cards;
	private List<OfferCard> path;

	/**
	 * Single-thread executor for all blocking input tasks.
	 */
	private final ExecutorService inputExecutor=Executors.newSingleThreadExecutor();
	
	public TUIView() throws IOException {}

	/**
	 * Provides the runtime dependencies required by the TUI after initialization.
	 * @param cards full card catalogue (for name/type lookup)
	 * @param path full offerCard catalogue (for offer rendering)
	 */
	@Override
	public void setDependencies(HashMap<String, Card> cards, List<OfferCard> path)
	{
		Scanner scanner=new Scanner(System.in);

		this.cards=cards;
		this.path=path;
		this.renderer=new TUIRenderer(cards, path);
		this.input=new InputHandler(scanner, this.renderer);
	}

	/**
	 * Display the introductory screen of the application.
	 */
	@Override
	public void intro()
	{
		renderer.intro();
	}

	/**
	 * Sets the local player instance associated with the view.
	 * @param me the local player
	 */
	@Override
	public void setPlayer(Player me)
	{
		this.me=me;
	}

	/**
	 * Updates the view with the latest game state snapshot.
	 * @param state the data transfer object containing the complete game state
	 */
	@Override
	public synchronized void update(GameDTO state)
	{
		lastState=state;
		renderer.showGame(state, me);
	}

	/**
	 * Update the lobby UI with the latest lobby entry state
	 * @param dto the lobby entry to display
	 */
	@Override
	public synchronized void updateLobbyStatus(LobbyStatusDTO.LobbyEntryDTO dto)
	{
		renderer.showLobby(dto, me);
	}

	/**
	 * Display an informational message to the user.
	 * @param msg the message to be shown to the user
	 */
	@Override
	public void showMessage(String msg)
	{
		renderer.showMessage(msg);
	}

	/**
	 * Display an error message to the user.
	 * @param error the error message to be shown
	 */
	@Override
	public void showError(String error)
	{
		renderer.showError(error);
	}

	/**
	 * Display the final match leaderboard.
	 * @param winners leaderboard data containing the final ranking
	 */
	@Override
	public void showLeaderBoard(LeaderBoardDTO winners)
	{
		renderer.showLeaderBoard(winners);
	}

	/**
	 * Prompt the user to enter a username and sends it tu the server.
	 * @param session active network session
	 * @param controller client controller managing local state
	 * @param retry {@code true} if the previous attempt was rejected (e.g., due to a duplicate username)
	 */
	@Override
	public void askPlayerUsername(Session session, ClientController controller, boolean retry)
	{
		inputExecutor.submit(() -> {
			try
			{
				renderer.showUsernamePrompt(retry);
				String username=input.readNonBlankLine("Username cannot be empty!");
				controller.setPendingUsername(username);
				session.setUsername(username);
			}
			catch(Exception e)
			{
				renderer.showError("Failed to send username: "+e.getMessage());
			}
		});
	}

	/**
	 * Shows the lobby selection menu and handles user input.
	 * @param session active network session
	 * @param dto current lobby status snapshot
	 */
	@Override
	public void askLobbySelection(Session session, LobbyStatusDTO dto)
	{
		this.lastLobbyState=dto;

		inputExecutor.submit(() -> {
			try
			{
				renderer.showLobbySelectionMenu(lastLobbyState);

				System.out.println("""
						
						1) Create a new game\
						
						2) Join an existing lobby\
						
						3) Refresh list\
						
						4) Exit game""");
				char choice=input.readValidChar(List.of('1', '2', '3', '4'));

				if(choice=='3')
				{
					session.requestLobbyList();
					return;
				}

				if(choice=='4')
				{
					session.disconnect();
					inputExecutor.shutdownNow();
					System.out.println("Exiting game... Goodbye!");
					return;
				}

				System.out.println("Enter lobby ID");
				String lobbyID=input.readNonBlankLine("Lobby ID cannot be empty!");

				int maxPlayers=0;
				if(choice=='1')
				{
					System.out.println("How many players (2-5):");
					maxPlayers=Character.getNumericValue(input.readValidChar(List.of('2', '3', '4', '5')));
				}

				session.setLobby(lobbyID, maxPlayers);
			}
			catch(Exception e)
			{
				renderer.showError("Impossible to connect to the lobby: "+e.getMessage());
			}
		});
	}

	/**
	 * Request the user to place theis totem on a path card.
	 * @param session active network session
	 */
	@Override
	public void askPlaceTotem(Session session)
	{
		inputExecutor.submit(() -> {
			try
			{
				session.placeTotem(input.readTotemPlacement(lastState));
			}
			catch(Exception e)
			{
				renderer.showError("Failed to send action: "+e.getMessage());
			}
		});
	}

	/**
	 * Handles the card selection phase for the user.
	 * @param session active network session
	 * @param cardsAmount number of cards the player is allowed to pick
	 */
	@Override
	public void askPickCards(Session session, int[] cardsAmount)
	{
		inputExecutor.submit(() -> {
			while(true)
			{
				try
				{
					List<String> selected=input.readCardPicks(lastState, cards, cardsAmount);
					List<Card> rows=Stream.concat(lastState.lowerRow().stream(), lastState.upperRow().stream()).map(id -> cards.get(id)).toList();

					InputValidator.validate(me, selected, rows);
					session.takeCard(selected);
					return;
				} catch(IllegalArgumentException|NotEnoughFoodException|InvalidCardSelectionException e)
				{
					renderer.showError("Invalid move: "+e.getMessage());
				} catch(Exception e)
				{
					renderer.showError("Failed to send action: "+e.getMessage());
					break;
				}
			}
		});
	}

	/**
	 * Display the global leaderboard retrieved from the database.
	 * @param dto global leaderboard data
	 */
    @Override
    public void showGlobalLeaderBoard(DatabaseDTO dto) {
        renderer.showGlobalLeaderBoard(dto, me);
    }

	/**
	 * Prompts the user after game end handles return-to-lobby flow.
	 * @param session active network session
	 */
	@Override
	public void askReturnToLobby(Session session)
	{
		inputExecutor.submit(() -> {
			try
			{
				renderer.showEndGamePrompt();
				input.readReturn();

				session.requestLobbyList();
			}
			catch(Exception e)
			{
				renderer.showError("Failed to request lobby list: "+e.getMessage());
			}
		});
	}
}
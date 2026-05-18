package it.polimi.ingsw.View.TUI;

import it.polimi.ingsw.Client.ClientPlayer;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.View.ViewInterface;

import java.io.IOException;
import java.util.*;

/**
 * Text-based user interface (TUI) implementation of the game's view.
 * <p>
 * This class connects the input reader, an internal event bus and the
 * various {@code Phase} implementations to present and interact with the
 * game through the console.
 */
public class TUI implements ViewInterface
{
	//Local state
	private GameDTO lastState;
	private ClientPlayer me;
	private HashMap<String, Card> cards;
	private List<OfferCard> path;

	private Renderer renderer;
	private final Scanner scanner=new Scanner(System.in);

	public TUI() throws IOException {}

	//ViewInterface - wiring
	/**
	 * Provides the dependencies that are not available at construction time
	 * (resolved after login, when the server confirm the player identity).
	 * @param cards full tribeCard catalogue (for name/type lookup)
	 * @param path full offerCard catalogue (for offer rendering)
	 */
	public void setDependencies(HashMap<String, Card> cards, List<OfferCard> path)
	{
		this.cards=cards;
		this.path=path;
		this.renderer=new Renderer(cards, path);
	}

	@Override
	public void setLocalPlayer(ClientPlayer me)
	{
		this.me=me;
	}

	//ViewInterface - display
	@Override
	public synchronized void update(GameDTO state)
	{
		lastState=state;
		renderer.renderGame(lastState, me);
	}

	@Override
	public synchronized void updateLobbyStatus(LobbyStatusDTO dto)
	{
		renderer.renderLobby(dto, me);
	}

	@Override
	public void showMessage(String msg)
	{
		renderer.showMessage(msg);
	}

	@Override
	public void showError(String error)
	{
		renderer.showError(error);
	}

	//ViewInterface - username
	@Override
	public String requirePlayerUsername(boolean retry)
	{
		renderer.clear();
		System.out.print(retry?"Username take. Enter Username: ":"Enter username: ");

		return scanner.nextLine().trim();
	}

	//ViewInterface - lobby selection
	@Override
	public void askLobbySelection(Session session, List<String> availableLobbies)
	{
		new Thread(() -> {
			try
			{
				renderer.clear();

				//Show available lobbies
				System.out.print(ANSI.CYAN+"Games waiting for players: "+ANSI.RESET);
				if(availableLobbies==null || availableLobbies.isEmpty())
					System.out.println(ANSI.RED+"No game found."+ANSI.RESET);
				else
					availableLobbies.forEach(name -> System.out.println("- "+ANSI.GREEN+name+ANSI.RESET));

				System.out.println("1) Create a new game\n2) Enter in an existing game");

				char choice=readValidChar(List.of('1', '2'));

				//Ask for lobby ID (create or join)
				String lobbyID;
				do
				{
					System.out.println("Insert lobby ID: ");
					System.out.print(ANSI.BOLD+"> "+ANSI.RESET);
					lobbyID=scanner.nextLine().trim();

					if(lobbyID.isEmpty())
						showError("Lobby ID cannot be null!");
				}
				while(lobbyID.isEmpty());

				int maxPlayers=0;
				if(choice=='1')
				{
					System.out.println("How many players (2-5):");
					maxPlayers=Character.getNumericValue(readValidChar(List.of('2', '3', '4', '5')));
				}

				session.setLobby(lobbyID, maxPlayers);

			}
			catch(Exception e)
			{
				showError("Impossible to connect to the lobby: "+e.getMessage());
			}
		}).start();
	}

	//ViewInterface - game actions
	@Override
	public void askPlaceTotem(Session session)
	{
		new Thread(() -> {
			try
			{
				session.placeTotem(placeTotemInput());
			}
			catch(Exception e)
			{
				showError("Failed to send action: "+e.getMessage());
			}
		}).start();
	}

	@Override
	public void askPickCards(Session session, int[] cardsAmount)
	{
		new Thread(() -> {
			try
			{
				session.takeCard(takeCardsInput(cardsAmount[0], cardsAmount[1]));
			}
			catch(Exception e)
			{
				showError("Failed to send action: "+e.getMessage());
			}
		}).start();
	}

	//INPUT
	private char placeTotemInput()
	{
		System.out.println("ACTION REQUEST: Place totem on a free path card.");

		List<OfferCardDTO> freeIDs=lastState.path().stream()
				.filter(p -> p.occupantID()==null)
				.toList();

		List<Character> validIDs=freeIDs.stream()
				.map(OfferCardDTO::id)
				.toList();

		System.out.println("Available path card");
		renderer.printPath(lastState, freeIDs);

		return readValidChar(validIDs);
	}

	private Set<String> takeCardsInput(int upperAmount, int lowerAmount)
	{
		String upper=upperAmount>0?upperAmount+" cards from the upper row":"";
		String lower=lowerAmount>0?lowerAmount+" cards from the lower row":"";

		System.out.println("ACTION REQUEST: Choose "+upper+" "+lower);

		Map<Integer, String> pickableUpper=new LinkedHashMap<>();
		Map<Integer, String> pickableLower=new LinkedHashMap<>();

		if(upperAmount>0)
		{
			for(int i=0; i<lastState.upperRow().size(); i++)
			{
				String id=lastState.upperRow().get(i);
				if(!cards.get(id).isEvent())
					pickableUpper.put(i+1, id);
			}
		}

		if(lowerAmount>0)
		{
			for(int i=0; i<lastState.lowerRow().size(); i++)
			{
				String id=lastState.lowerRow().get(i);
				if(!cards.get(id).isEvent())
					pickableLower.put(i+1, id);
			}
		}

		return pickCards(pickableUpper, pickableLower, upperAmount, lowerAmount);
	}

	private Set<String> pickCards(Map<Integer, String> upperPickable, Map<Integer, String> lowerPickable, int upperAmount, int lowerAmount)
	{
		Set<String> chosen=new HashSet<>();
		int pickedUpper=0, pickedLower=0;

		while(pickedUpper<upperAmount || pickedLower<lowerAmount)
		{
			System.out.printf(ANSI.BOLD+"Pick from %s: "+ANSI.RESET,
					(pickedUpper<upperAmount && pickedLower<lowerAmount)?"upper or lower":
							pickedUpper<upperAmount?"upper":"lower");

			String[] parts=scanner.nextLine().trim().split(" ");
			if(parts.length!=2)
			{
				showError("Format: <u/l> <position> e.g. 'u 2'");
				continue;
			}

			String row=parts[0];
			int index;

			try
			{
				index=Integer.parseInt(parts[1]);
			}
			catch(NumberFormatException e)
			{
				showError("Invalid input format!");
				continue;
			}

			if(row.equals("u"))
			{
				if(pickedUpper>=upperAmount) showError("No more cards to pick from upper row.");
				else if(!upperPickable.containsKey(index)) showError("Invalid upper position.");
				else
				{
					chosen.add(upperPickable.get(index));
					upperPickable.remove(index);
					pickedUpper++;
				}
			}
			else if(row.equals("l"))
			{
				if(pickedLower>=lowerAmount) showError("No more cards to pick from lower row.");
				else if(!lowerPickable.containsKey(index)) showError("Invalid lower position.");
				else
				{
					chosen.add(lowerPickable.get(index));
					lowerPickable.remove(index);
					pickedLower++;
				}
			}
			else
				showError("Row must be 'u' or 'l'.");
		}

		return chosen;
	}

	//Input validator
	private char readValidChar(List<Character> valid)
	{
		System.out.print(ANSI.BOLD+"> "+ANSI.RESET);
		
		while(true)
		{
			String line=scanner.nextLine().trim();
			if(line.length()==1 && valid.contains(line.charAt(0)))
				return line.charAt(0);

			System.out.print(ANSI.RED+"Invalid input!"+ANSI.RESET+" Try again\n"+ANSI.BOLD+"> "+ANSI.RESET);
		}
	}
}
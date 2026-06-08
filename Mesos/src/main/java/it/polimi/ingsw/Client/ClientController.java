package it.polimi.ingsw.Client;

import it.polimi.ingsw.DTOs.DatabaseDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LeaderBoardDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.TribeCard;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Network.client.SessionFactory;
import it.polimi.ingsw.Network.common.packets.PacketHandlerContext;
import it.polimi.ingsw.Utils.CardLoader;
import it.polimi.ingsw.Utils.States.PickCardState;
import it.polimi.ingsw.Utils.States.TotemPlacingState;
import it.polimi.ingsw.View.ViewInterface;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * Controller responsible for coordinating the communication between the server, the local game state, and the user view.<p>
 * The controller manages:
 * <ul>
 *     <li>Connection establishment through socket or RMI sessions</li>
 *     <li>Initial handshake and username registration</li>
 *     <li>Incoming packet handling through the {@link EventBus}</li>
 *     <li>Local synchronisation of the player's state</li>
 *     <li>Delegation of user interaction to the {@link ViewInterface}</li>
 *     <li>Turn-based action execution according to the current game state</li>
 * </ul>
 * The controller maintains a local copy of:
 * <ul>
 *     <li>The current {@link GameDTO}</li>
 *     <li>The local {@link Player}</li>
 *     <li>All available cards loaded from resources</li>
 * </ul>
 * Communication with the server is event-driven and relies on packets received
 * asynchronously from the active {@link Session}.
 */
public class ClientController implements PacketHandlerContext
{
	private final ViewInterface view;
	private final ClientConfig config;
	private Session session;
	private final EventBus bus=new EventBus();

	//local resource for view
	private Player me;
	private final HashMap<String, Card> cards=new HashMap<>(initializeLocalCard(CardLoader.loadTribeCard()));

	private GameDTO lastState;

	private String pendingUsername;
    private Runnable pendingAction=null;

	private boolean lobbySelectionActive=false;
	private boolean inUsernamePhase=true;

	public ClientController(ClientConfig config, ViewInterface view) throws IOException
	{
		this.config=config;
		this.view=view;
	}

	/**
	 * Starts the client lifecycle.<p>
	 * The execution flow consists of:
	 * <ol>
	 *     <li>Initializing the view dependencies</li>
	 *     <li>Connecting to the server</li>
	 *     <li>Executing the username handshake</li>
	 *     <li>Entering the main packet-processing loop</li>
	 * </ol>
	 * Incoming packets are consumed from the {@link EventBus} and delegated
	 * to the appropriate view or local synchronization logic.
	 * @throws InterruptedException if the client thread is interrupted while waiting for packets
	 * @throws IOException if an I/O error occurs during initialization
	 */
	public void run() throws InterruptedException, IOException
	{
		view.setDependencies(cards, CardLoader.loadPath());

		//connection
		session=connectToServer();

		Thread pingThread = new Thread(() -> {
			while (true) {
				try {
					Thread.sleep(5000);
					session.sendPing();
				} catch (Exception _) { }
			}
		});

        pingThread.setDaemon(true);
		pingThread.start();

        Heartbeat heartbeat = new Heartbeat(() -> view.showError("Lost connection to server"));
        Thread heartbeatThread = new Thread(heartbeat);
        heartbeatThread.setDaemon(true);
        heartbeatThread.start();

		view.intro();
		view.askPlayerUsername(session, this, false);

		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			try {
				session.disconnect();
			} catch (Exception e) { }
		}));

		//game loop
		while(true)
		{
			bus.take().execute(this);
		}
	}

	//CONNECTION
	/**
	 * Continuously attempts to establish a connection with the server using the transport
	 * protocol specified in the {@link ClientConfig}.<p>
	 * Supported connection types are:
	 * <ul>
	 *     <li>{@code socket}</li>
	 *     <li>{@code rmi}</li>
	 * </ul>
	 * If the connection attempt fails, the method waits two seconds before retrying.
	 * @return the initialized {@link Session}
	 */
	private Session connectToServer()
	{
		while(true)
		{
			try
			{
				return switch (config.connectionType) {
					case "socket" -> SessionFactory.createSocketSession(config.host, config.port, bus::post);
					case "rmi" -> SessionFactory.createRMISession(config.host, config.port, bus::post);
					default -> throw new IllegalStateException("Unexpected connection type: " + config.connectionType);
				};
			}
			catch (Exception e)
			{
				System.err.println("[ERROR] Failed to connect to server: " + e.getMessage());
				System.out.println("Retrying connecting in 2 seconds...");
				try	{Thread.sleep(2000);}
				catch(InterruptedException _) {}
			}
		}
	}

	//TURN LOGIC
	/**
	 * Checks whether the local player is currently the active player.<p>
	 * The active player is assumed to be the first player in the turn order list.
	 * @return {@code true} if it is the local player's turn; {@code false} otherwise
	 */
	private boolean isMyTurn()
	{
		if(lastState.turnOrder()==null || lastState.turnOrder().isEmpty())
			return false;

		return lastState.players().getFirst().id().equals(me.getId());
	}

	/**
	 * Execute the action requested by the current game state.<p>
	 * Depending on the active state, the controller delegates the
	 * interaction to the corresponding view method
	 */
	private void performAction()
	{
		switch(lastState.gameState())
		{
			case TotemPlacingState.STATE_NAME -> pendingAction=() -> view.askPlaceTotem(session);
			case PickCardState.STATE_NAME -> pendingAction=() ->view.askPickCards(session, getRequestAmount());
			default -> pendingAction=null;
		}
        if(pendingAction!=null)
            pendingAction.run();
	}

	/**
	 * Retrieves the amount of cards that the local player is allowed to pick from the upper and lower boards row.<p>
	 * The information is extracted from the path cell currently occupied by the local player.
	 * @return an array where:
	 * <ul>
	 *     <li>index: {@code 0} represents the allowed upper-row amount</li>
	 *     <li>index: {@code 1} represents the allowed lower-row amount</li>
	 * </ul>
	 */
	private int[] getRequestAmount()
	{
		if(me==null || lastState==null)
			return new int[] {0,0};

		return lastState.path().stream()
				.filter(c -> (c.occupantID()!=null && c.occupantID().equals(me.getId())))
				.findFirst()
				.map(c -> new int[] {c.upperAmount(), c.lowerAmount()})
				.orElse(new int[]{0,0});
	}

	//LOCAL STATE SYNC
	/**
	 * Syncs the local {@link Player} (food, prestige, new tribe cards)
	 * @param dto the latest {@link GameDTO} to sync
	 */
	private void updateLocalPlayer(GameDTO dto)
	{
		if(me==null)
		{
			dto.players().stream()
					.filter(p -> p.nickname().equals((pendingUsername)))
					.findFirst()
					.ifPresent(p -> {
						me=new Player(p.id(), p.nickname());
						view.setPlayer(me);
					});
		}
		else
		{
			dto.players().stream()
					.filter(p -> p.nickname().equals((me.getNickname())))
					.findFirst()
					.ifPresent(p -> {
						List<String> localCardsIDs=me.getTribe().getCards().stream().map(Card::getId).toList();

						p.tribe().stream()
								.filter(id -> !localCardsIDs.contains(id))
								.forEach(id -> me.addToTribe((TribeCard)cards.get(id)));

						me.setFood(p.food());
						me.setPrestigePoint(p.prestige());
					});
		}
	}

	/**
	 * Creates a lookup table that associates each card ID with its corresponding card instance.
	 * @param cards the list of cards to index
	 * @return a {@link HashMap} mapping card IDs to cards
	 */
	private HashMap<String, Card> initializeLocalCard(List<Card> cards)
	{
		HashMap<String, Card> table=new HashMap<>();

		for(Card c:cards)
			table.put(c.getId(), c);

		return table;
	}

	/**
	 * Sets the temporary username chosen by the user during the initial handshake phase,
	 * pending availability confirmation and official registration from the server.
	 * @param username the username requested by the local player
	 */
	public void setPendingUsername(String username) {this.pendingUsername=username;}

    public Session getSession()
    {
        return session;
    }

	/**
	 * Requests user interaction to select or create a game lobby.<p>
	 * If the local {@link Player} has not been initialised yet, this method initialises it
	 * by binding the unique UUID assigned by the server to the previously registered username, and then
	 * registers it within the view.
	 * @param dto the dto containing the current state of all available lobbies
	 * @param id the UUID assigned by the server to this client
	 */
    @Override
    public synchronized void askLobbySelection(LobbyStatusDTO dto, UUID id)
    {
		inUsernamePhase=false;

		if(this.me==null)
		{
			this.me=new Player(id.toString(), this.pendingUsername);
			view.setPlayer(me);
		}

		if(!lobbySelectionActive)
		{
			lobbySelectionActive=true;
			view.askLobbySelection(session, dto);
		}
    }

	/**
	 * Notifies the view of a state change within a specific lobby, allowing a real-time
	 * graphical updates of the waiting room.
	 * @param dto the update information regarding the single modified entry
	 */
    @Override
    public void updateLobbyStatus(LobbyStatusDTO.LobbyEntryDTO dto)
	{
        view.updateLobbyStatus(dto);
    }

	/**
	 * Forces a complete refresh and redraw of the available lobbies list within the view,
	 * typically in response to an explicit refresh command or a global list structural change on the server.
	 * @param dto the update list containing all currently active lobbies on the server
	 */
	@Override
	public void lobbyListRefresh(LobbyStatusDTO dto)
	{
		view.askLobbySelection(session, dto);
	}

	/**
	 * Handles the reception of a global game state update from the server.<p>
	 * The execution flow consist of:
	 * <ol>
	 *     <li>Resetting any active pending actions and disabling lobby selection</li>
	 *     <li>Synchronizing the local player</li>
	 *     <li>Updating the local copy of the full game state</li>
	 *     <li>Delegating the visual redraw to the view and executing turn actions if it is this player's turn</li>
	 * </ol>
	 * @param dto the latest {@link GameDTO} containing the full game state of the match
	 */
    @Override
    public synchronized void onGameUpdate(GameDTO dto) {
		pendingAction=null;
		lobbySelectionActive=false;

		lastState = dto;
        updateLocalPlayer(dto);
        view.update(dto);

        if (isMyTurn())
		{
			try{
				Thread.sleep(100);
			}
			catch(InterruptedException ignored) {}

			performAction();
		}
    }

	/**
	 * Handles an error packet or sent by the server (e.g., an invalid move).<p>
	 * Display the error message via the view and, if previously requested action was interrupted
	 * and marked as pending, automatically re-runs it to allow the user to retry their interaction.
	 * @param error the descriptive message of the error to be displayed
	 */
    @Override
    public void showError(String error) {
        view.showError(error);

		if(inUsernamePhase)
			view.askPlayerUsername(session, this, true);

		if(pendingAction!=null)
			pendingAction.run();
    }

	/**
	 * Handles the end of the current game, instructing the view to display the final
	 * match standings and the global player rankings.
	 * @param dto the leaderboard containing finals scores and placements af all participants
	 * @param DBdto the database DTO containing global player rankings
	 */
    @Override
    public synchronized void onEndGame(LeaderBoardDTO dto, DatabaseDTO DBdto) {
		lobbySelectionActive=false;
		lastState=null;

        view.showLeaderBoard(dto);
		view.showGlobalLeaderBoard(DBdto);
		view.askReturnToLobby(session);
	}

	/**
	 * Dispatches the global leaderboard data retrieved from the server's database
	 * to the view presentation.
	 * @param dto the database DTO containing global player rankings
	 */
	@Override
    public void sendLeaderBoard(DatabaseDTO dto)
    {
        view.showGlobalLeaderBoard(dto);
    }
}

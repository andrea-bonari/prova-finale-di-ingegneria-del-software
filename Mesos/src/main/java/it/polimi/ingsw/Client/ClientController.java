package it.polimi.ingsw.Client;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.DTOs.PlayerDTO;
import it.polimi.ingsw.DTOs.WinnersDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.TribeCard;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Network.client.SessionFactory;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Utils.CardLoader;
import it.polimi.ingsw.Utils.States.PickCardState;
import it.polimi.ingsw.Utils.States.TotemPlacingState;
import it.polimi.ingsw.View.ViewInterface;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;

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
 *     <li>The local {@link ClientPlayer}</li>
 *     <li>All available cards loaded from resources</li>
 * </ul>
 * Communication with the server is event-driven and relies on packets received
 * asynchronously from the active {@link Session}.
 */
public class ClientController
{
	private final ViewInterface view;
	private final ClientConfig config;
	private Session session;
	private final EventBus bus=new EventBus();

	//local resource for view
	private ClientPlayer me;
	private final HashMap<String, Card> cards=new HashMap<>(initializeLocalCard(CardLoader.loadTribeCard()));

	private GameDTO lastState;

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
					if(!session.isConnected()) {
						// TODO: handle disconnection
					}
					Thread.sleep(5000);
					session.sendPing();
				} catch (Exception _) { }
			}
		});
		pingThread.start();


		//handshake
		me=executeHandshake();
		view.setLocalPlayer(me);

		//game loop
		while(true)
		{
			switch(bus.take())
			{
				case Packet.InitLobbyPacket(List<String> availableLobbies, _) -> {
					view.askLobbySelection(session, availableLobbies);
				}
				case Packet.LobbySelectedPacket(boolean _) -> {}
				case Packet.LobbyStatusPacket(LobbyStatusDTO dto) -> {
					view.updateLobbyStatus(dto);
				}
				case Packet.GamePacket(GameDTO dto) -> {
					updateLocalPlayer(dto);
					lastState=dto;
					view.update(dto);

					if(isMyTurn())
						performAction();
				}
				case Packet.ErrorPacket(String error) -> {
					view.showError(error);
					continue;
				}
				case Packet.EndGamePacket(WinnersDTO dto) -> {
					//view.showLeaderBoard(dto);
				}
				default -> {}
			}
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

	/**
	 * Asks the user for a username, sends it to the server, and waits for the
	 * server response. Loops until the server accepts the username.
	 * @return the local {@link ClientPlayer}
	 * @throws InterruptedException if something went wrong
	 */
	private ClientPlayer executeHandshake() throws InterruptedException
	{
		boolean retry=false;

		while(true)
		{
			String username=view.requirePlayerUsername(retry);

			try {
				session.setUsername(username);
			}
			catch(Exception e)
			{
				view.showError("Failed to send username: "+e.getMessage());
				continue;
			}

			switch(bus.take())
			{
				case Packet.InitLobbyPacket packet -> {
					bus.post(packet);
					return new ClientPlayer(packet.id().toString(), username);
				}
				case Packet.ErrorPacket(String error) -> {
					view.showError("Login failed: "+error);
					retry=true;
				}
				case Packet packet -> {}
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
			case TotemPlacingState.STATE_NAME -> view.askPlaceTotem(session);
			case PickCardState.STATE_NAME -> view.askPickCards(session, getRequestAmount());
			default -> {}
		}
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
		return lastState.path().stream()
				.filter(c -> (c.occupantID()!=null && c.occupantID().equals(me.getId())))
				.findFirst()
				.map(c -> new int[] {c.upperAmount(), c.lowerAmount()})
				.orElse(new int[]{0,0});
	}

	//LOCAL STATE SYNC
	/**
	 * Syncs the local {@link ClientPlayer} (food, prestige, new tribe cards)
	 * @param dto the latest {@link GameDTO} to sync
	 */
	private void updateLocalPlayer(GameDTO dto)
	{
		PlayerDTO meDTO=dto.players().stream()
				.filter(p -> p.id().equals(me.getId()))
				.findFirst()
				.orElseThrow();

		me.setFood(meDTO.food());
		me.setPrestigePoint(meDTO.prestige());

		List<String> localCardsIDs=me.getTribe().getCards().stream().map(Card::getId).toList();

		meDTO.tribe().stream()
				.filter(id -> !localCardsIDs.contains(id))
				.forEach(id -> me.addToTribe((TribeCard)cards.get(id)));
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
}
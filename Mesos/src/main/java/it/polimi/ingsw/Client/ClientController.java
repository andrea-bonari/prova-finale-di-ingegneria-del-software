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
import java.util.UUID;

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

	public void run() throws InterruptedException, IOException
	{
		//connection
		session=connectToServer();

		//handshake
		me=executeHandshake();
		view.setDependencies(me, cards, CardLoader.loadPath());

		//game loop
		while(true)
		{
			switch(bus.take())
			{
				case Packet.InitLobbyPacket(List<String> availableLobbies) -> {
					view.askLobbySelection(session, availableLobbies);
				}
				case Packet.LobbySelectedPacket(boolean _) -> {}
				case Packet.LobbyStatusPacket(LobbyStatusDTO dto) -> {
					view.updateLobbyStatus(dto);
				}
				case Packet.GamePacket(GameDTO dto) -> {
					System.out.println(dto);
					updateLocalPlayer(dto);
					view.update(dto);
					lastState=dto;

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
					return new ClientPlayer(UUID.nameUUIDFromBytes(username.getBytes()).toString(), username);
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
	private boolean isMyTurn()
	{
		if(lastState.turnOrder()==null || lastState.turnOrder().isEmpty())
			return false;

		return lastState.players().getFirst().id().equals(me.getId());
	}

	private void performAction()
	{
		switch(lastState.gameState())
		{
			case TotemPlacingState.STATE_NAME -> view.askPlaceTotem(session);
			case PickCardState.STATE_NAME -> view.askPickCards(session, getRequestAmount());
			default -> {}
		}
	}

	private int[] getRequestAmount()
	{
		return lastState.path().stream()
				.filter(c -> c.occupantID().equals(me.getId()))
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

	private HashMap<String, Card> initializeLocalCard(List<Card> cards)
	{
		HashMap<String, Card> table=new HashMap<>();

		for(Card c:cards)
			table.put(c.getId(), c);

		return table;
	}
}
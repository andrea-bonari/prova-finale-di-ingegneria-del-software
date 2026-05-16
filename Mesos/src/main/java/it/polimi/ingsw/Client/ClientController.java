package it.polimi.ingsw.Client;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyDTO;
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
	private String username;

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
		session=login();
		username=session.getUsername();

		me=new ClientPlayer(UUID.nameUUIDFromBytes(username.getBytes()).toString(), username);
		view.setDependencies(me, cards, CardLoader.loadPath());

		while(true)
		{
			switch(bus.take())
			{
				case Packet.GamePacket(GameDTO dto) -> {
					view.update(dto);
					updateLocalPlayer(dto);
					lastState=dto;

					if(isMyTurn())
						performAction();
				}
				case Packet.ErrorPacket(String error) -> {
					view.showError(error);
					continue;
				}
				case Packet.LobbyPacket(LobbyDTO dto) -> {
					view.showLobby(dto);
					continue;
				}
				case Packet.EndGamePacket(WinnersDTO dto) -> {
					//view.showLeaderBoard(dto);
					return;
				}
			}
		}
	}

	private Session login()
	{
		Session serverSession=null;
		boolean retry=false;

		while(serverSession == null)
		{
			String username = view.requirePlayerUsername(retry);

			try
			{
				serverSession = switch (config.connectionType) {
					case "socket" -> SessionFactory.createSocketSession(config.host, config.port, username, bus::post);
					case "rmi" -> SessionFactory.createRMISession(config.host, config.port, username, bus::post);
					default -> throw new IllegalStateException("Unexpected connection type: " + config.connectionType);
				};
			}
			catch (Exception e)
			{
				System.err.println("[ERROR] Failed to connect to server: " + e.getMessage());
			}

			retry = true;
		}

		return serverSession;
	}

	private boolean isMyTurn()
	{
		if(lastState.turnOrder()==null || lastState.turnOrder().isEmpty())
			return false;

		return lastState.players().getFirst().nickname().equals(username);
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
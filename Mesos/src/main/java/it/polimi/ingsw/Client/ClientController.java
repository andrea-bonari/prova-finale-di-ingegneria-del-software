package it.polimi.ingsw.Client;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyDTO;
import it.polimi.ingsw.DTOs.WinnersDTO;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Network.client.SessionFactory;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Utils.CardLoader;
import it.polimi.ingsw.View.ViewInterface;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

public class ClientController
{
	private final ViewInterface view;
	private final ClientConfig config;
	private Session session;
	private final EventBus bus=new EventBus();
	private String username;

	//local resource for view
	private Player me;

	private GameDTO lastState;

	public ClientController(ClientConfig config, ViewInterface view)
	{
		this.config=config;
		this.view=view;
	}

	public void run() throws InterruptedException, IOException
	{
		session=login();
		username=session.getUsername();

		me=new Player(UUID.nameUUIDFromBytes(username.getBytes()).toString(), username);
		view.setDependencies(me, CardLoader.loadTribeCard(), CardLoader.loadPath());

		new InputReader(bus);

		while(true)
		{
			switch(bus.take())
			{
				case Packet.GamePacket(GameDTO dto) -> {
					view.update(dto);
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
//		try
//		{
//			switch(lastState.gamePhase())
//			{
//				case "TOTEM_PHASE" -> {
//					int slot=view.askPlaceTotem();
//					session.placeTotem(slot);
//				}
//				case "PATH_PHASE" -> {
//					int[] amount=getRequestAmount();
//					Set<String> chosen=view.askTakeCards(amount[0], amount[1]);
//					session.takeCard(chosen);
//				}
//				default -> {}
//			}
//		} catch(Exception e)
//		{
//			view.showError("Failed to send action: "+e.getMessage());
//		}
	}

	private int[] getRequestAmount()
	{
		return lastState.path().stream()
				.filter(c -> c.occupantID().equals(me.getId()))
				.findFirst()
				.map(c -> new int[] {c.upperAmount(), c.lowerAmount()})
				.orElse(new int[]{0,0});
	}
}
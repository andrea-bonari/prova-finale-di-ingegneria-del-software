package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.DTOs.DTOMapper;
import it.polimi.ingsw.DTOs.DatabaseDTO;
import it.polimi.ingsw.Network.common.packets.EndGamePacket;
import it.polimi.ingsw.Network.common.packets.ErrorPacket;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.GameLobby;
import it.polimi.ingsw.Network.server.Lobby.Lobby;
import it.polimi.ingsw.Utils.Database;

public class EndGameEvent implements Event {

	@Override
	public void execute(ConnectionManager connectionManager, Lobby lobby, Event.EventSender sender) {
		try {
			GameLobby gameLobby = lobby.asGameLobby();
			Controller controller = gameLobby.getController();

			lobby.broadcast(new EndGamePacket(DTOMapper.toDTO(controller.getLeaderBoard()),
					new DatabaseDTO(Database.getInstance().getLeaderBoard(lobby.getPlayerCount()))));

			connectionManager.destroyGameLobby(lobby.getLobbyId());
		} catch (Exception e) {
			connectionManager.sendToPlayer(sender.uuid(),
					new ErrorPacket("Failed to execute TakeCardEvent: " + e.getMessage()));
		}
	}
}
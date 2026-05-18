package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.GameLobby;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

import java.util.UUID;

public class SelectLobbyEvent implements Event {
    public final String selectedLobbyId;
	public final int maxPlayers;

    public SelectLobbyEvent(String selectedLobbyId, int maxPlayers) {
        this.selectedLobbyId = selectedLobbyId;
		this.maxPlayers = maxPlayers;
    }

    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        try {
			String playerUsername=connectionManager.getUsername(sender.uuid());
			GameLobby gameLobby = connectionManager.getGameLobby(selectedLobbyId);

			//new lobby
			if(gameLobby==null && maxPlayers!=0)
				gameLobby=connectionManager.createNewLobby(selectedLobbyId, maxPlayers);
			else { //existing lobby
				if(gameLobby.getPlayerCount()>=gameLobby.getController().getMaxPlayers()) {
					connectionManager.sendToPlayer(sender.uuid(), new Packet.ErrorPacket("Lobby is full."));
					connectionManager.sendToPlayer(sender.uuid(), new Packet.InitLobbyPacket(connectionManager.getAvailableLobbies()));
					return;
				}
			}

			//adding player to the lobby
			connectionManager.addPlayerToLobby(sender.uuid(), selectedLobbyId, playerUsername);
			gameLobby.getController().addPlayer(new Player(UUID.nameUUIDFromBytes(playerUsername.getBytes()).toString(), playerUsername));

			connectionManager.sendToPlayer(sender.uuid(), new Packet.LobbySelectedPacket(gameLobby.getPlayerCount()==1));

			//game start or lobby state
			if(gameLobby.getController().canStartGame()) {
				gameLobby.getController().requestStartGame();

				gameLobby.broadcast(new Packet.GamePacket(gameLobby.getController().gameSnapshot()));
			}
			else
				gameLobby.broadcast(new Packet.LobbyStatusPacket(gameLobby.getController().lobbyStatusSnapshot()));

		} catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new Packet.ErrorPacket("Failed to select lobby: " + e.getMessage()));
            return;
        }
    }
}

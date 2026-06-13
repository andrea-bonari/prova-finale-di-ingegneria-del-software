package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.ErrorPacket;
import it.polimi.ingsw.Network.common.packets.InitLobbyPacket;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.GameLobby;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

public class SendUsernameEvent implements Event {
    public final String username;

    public SendUsernameEvent(String username) {
        this.username = username;
    }

    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        try {
			//Input validation
            if(username == null || username.isBlank()) {
                connectionManager.sendToPlayer(sender.uuid(),
                        new ErrorPacket("Username cannot be empty."));
                return;
            }

			//Reconnection or duplicate username
            if (connectionManager.hasPlayer(username))
			{
				GameLobby lobbyTmp=connectionManager.getPlayerLobby(username);

				//RECONNECT: disconnected player already in a game
                if(lobbyTmp!=null && lobbyTmp.getController().getPlayer(username)!=null)
				{
					Player p=lobbyTmp.getController().getPlayer(username);
					if(!p.connected || p.unstable)
					{
						connectionManager.reconnectRemap(username, lobbyTmp, sender.uuid());
						return;
                    }
                }

				//Username already exist
				connectionManager.sendToPlayer(sender.uuid(), new ErrorPacket("Username already taken."));
				return;
            }

			//Natural flow (registration and lobby packet)
			connectionManager.setUsername(sender.uuid(), this.username);
			connectionManager.sendToPlayer(sender.uuid(), new InitLobbyPacket(connectionManager.lobbiesStatus(), sender.uuid(), false));
        }
		catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new ErrorPacket("Failed to register username: " + e.getMessage()));
        }
    }
}

package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.ErrorPacket;
import it.polimi.ingsw.Network.common.packets.InitLobbyPacket;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.GameLobby;
import it.polimi.ingsw.Network.server.Lobby.Lobby;
import it.polimi.ingsw.Utils.Logger;

public class SendUsernameEvent implements Event {
    public final String username;

    public SendUsernameEvent(String username) {
        this.username = username;
    }

    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        try {
            if(username == null || username.isBlank()) {
                connectionManager.sendToPlayer(sender.uuid(),
                        new ErrorPacket("Username cannot be empty."));
                return;
            }

            if (connectionManager.hasPlayer(username)) {
				Logger.debug("Player esistente");
				GameLobby lobbyTmp = connectionManager.getPlayerLobby(username);
                if (lobbyTmp != null)
				{
					Logger.debug("Player in lobby");
					Player p=lobbyTmp.getController().getPlayer(username);
					if(p!=null && !p.connected)
					{
						Logger.debug("Player disconnesso");
						connectionManager.reconnectRemap(username, lobbyTmp, sender.uuid());
						//lobbyTmp.handleReconnection(username);
						return;
					}
					return;
                }

				connectionManager.sendToPlayer(sender.uuid(), new ErrorPacket("Username already taken."));
				return;
            }

			connectionManager.setUsername(sender.uuid(), this.username);
			connectionManager.sendToPlayer(sender.uuid(), new InitLobbyPacket(connectionManager.getAvailableLobbies(), sender.uuid()));
        }
		catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new ErrorPacket("Failed to register username: " + e.getMessage()));
        }
    }
}

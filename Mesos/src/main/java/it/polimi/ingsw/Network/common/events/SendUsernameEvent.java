package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Network.common.packets.ErrorPacket;
import it.polimi.ingsw.Network.common.packets.InitLobbyPacket;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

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


			//TODO: use for reconnection
			if(connectionManager.hasPlayer(this.username))
			{
				connectionManager.sendToPlayer(sender.uuid(), new ErrorPacket(""));
				return;
			}

			connectionManager.setUsername(sender.uuid(), this.username);
			connectionManager.sendToPlayer(sender.uuid(), new InitLobbyPacket(connectionManager.lobbiesStatus(), sender.uuid()));
        }
		catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new ErrorPacket("Failed to register username: " + e.getMessage()));
        }
    }
}

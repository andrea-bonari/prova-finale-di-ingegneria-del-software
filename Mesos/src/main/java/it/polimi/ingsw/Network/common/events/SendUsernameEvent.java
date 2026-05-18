package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Network.common.packets.Packet;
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
                        new Packet.ErrorPacket("Username cannot be empty"));
                return;
            }

			connectionManager.setUsername(sender.uuid(), this.username);

			connectionManager.sendToPlayer(sender.uuid(), new Packet.InitLobbyPacket(connectionManager.getAvailableLobbies(), sender.uuid()));
        }
		catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new Packet.ErrorPacket("Failed to register username: " + e.getMessage()));
        }
    }
}

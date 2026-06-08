package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Network.common.packets.PingPacket;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

/**
 * Event sent by the client to check connectivity with the server.
 */
public class PingEvent implements Event {
    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        connectionManager.refreshPlayerConnection(sender.uuid());
        connectionManager.sendToPlayer(sender.uuid(), new PingPacket());
    }
}

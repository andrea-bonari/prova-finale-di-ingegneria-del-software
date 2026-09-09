package it.polimi.ingsw.network.common.events;

import it.polimi.ingsw.network.common.packets.PingPacket;
import it.polimi.ingsw.network.server.ConnectionManager;
import it.polimi.ingsw.network.server.lobby.Lobby;

/**
 * Event sent by the client to check connectivity with the server.
 */
public class PingEvent implements Event {

    /**
     * Executes the ping event logic by refreshing the player's connection and sending a ping packet back to the client.
     *
     * @param connectionManager the server's connection manager, for sending responses or broadcasting
     * @param lobby             the lobby context in which the event is executed
     * @param sender            the unique identifier of the player who sent the event
     */
    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        connectionManager.refreshPlayerConnection(sender.uuid());
        connectionManager.sendToPlayer(sender.uuid(), new PingPacket());
    }
}

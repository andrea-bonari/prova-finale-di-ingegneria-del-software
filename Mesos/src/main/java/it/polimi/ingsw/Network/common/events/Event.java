package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

import java.io.Serializable;
import java.util.UUID;

/**
 * Client-to-server command executed on the controller.
 */
public interface Event extends Serializable {
    record EventSender(UUID uuid, String username) {}
    /**
     * Executes the event logic with access to networking and controller state.
     *
     * @param connectionManager the server's connection manager, for sending responses or broadcasting
     * @param lobby the lobby context in which the event is executed
     * @param senderUUID the unique identifier of the player who sent the event
     */
    void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender);
}

package it.polimi.ingsw.network.common.events;

import it.polimi.ingsw.network.server.ConnectionManager;
import it.polimi.ingsw.network.server.lobby.Lobby;

import java.io.Serializable;
import java.util.UUID;

/**
 * Client-to-server command executed on the controller.
 */
public interface Event extends Serializable {
    /**
     * Represents the sender of an event, encapsulating the unique identifier and username of the player who sent the event.
     * This record is used to provide context about the origin of the event when executing it on the server side.
     *
     * @param uuid     the unique identifier of the player who sent the event
     * @param username the username of the player who sent the event
     */
    record EventSender(UUID uuid, String username) {
    }

    /**
     * Executes the event logic with access to networking and controller state.
     *
     * @param connectionManager the server's connection manager, for sending responses or broadcasting
     * @param lobby             the lobby context in which the event is executed
     * @param sender            the unique identifier of the player who sent the event
     */
    void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender);
}

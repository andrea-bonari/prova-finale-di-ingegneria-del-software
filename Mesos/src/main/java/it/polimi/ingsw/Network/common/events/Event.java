package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Network.server.ConnectionManager;

import java.io.Serializable;

/**
 * Client-to-server command executed on the controller.
 */
public interface Event extends Serializable {
    /**
     * Executes the event logic with access to networking and controller state.
     *
     * @param controller game controller
     * @param connectionManager connection registry
     * @param senderUsername username of the sender
     */
    void execute(Controller controller, ConnectionManager connectionManager, String senderUsername);
}

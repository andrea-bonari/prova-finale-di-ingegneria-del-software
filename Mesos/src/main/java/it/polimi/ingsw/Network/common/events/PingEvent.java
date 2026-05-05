package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Network.server.ConnectionManager;

/**
 * Event sent by the client to check connectivity with the server.
 */
public class PingEvent implements Event {
    @Override
    public void execute(Controller controller, ConnectionManager connectionManager, String senderUsername) {
        // TODO: implement heartbeat
    }
}

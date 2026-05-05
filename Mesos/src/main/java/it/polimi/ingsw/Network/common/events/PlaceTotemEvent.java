package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Network.Controller;
import it.polimi.ingsw.Network.server.ConnectionManager;

/**
 * Event sent by the client to request placing a totem on the board.
 */
public class PlaceTotemEvent implements Event {
    private final int pos;

    public PlaceTotemEvent(int pos) {
        this.pos = pos;
    }

    @Override
    public void execute(Controller controller, ConnectionManager connectionManager, String senderUsername) {
        // controller.placeTotem(senderUsername, pos);
    }
}
package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Network.Controller;
import it.polimi.ingsw.Network.server.ConnectionManager;

import java.io.Serializable;

public interface Event extends Serializable {
    void execute(Controller controller, ConnectionManager connectionManager, String senderUsername);
}

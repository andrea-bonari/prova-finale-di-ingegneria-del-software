package it.polimi.ingsw.Network.common;

import java.io.Serializable;

public interface Event extends Serializable {
    void execute(Controller controller);
}

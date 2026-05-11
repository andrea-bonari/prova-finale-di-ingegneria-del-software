package it.polimi.ingsw.Network.common.packets;

import java.io.Serializable;
import it.polimi.ingsw.View.ViewInterface;

/**
 * Marker interface for network packets exchanged between client and server.
 */
public interface Packet extends Serializable {
    /**
     * Executes the packet's logic using the provided view handler.
     * @param handler The view handler to use for executing the packet.
     */
    void execute(ViewInterface handler);
}

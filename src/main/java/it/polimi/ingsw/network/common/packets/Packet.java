package it.polimi.ingsw.network.common.packets;

import java.io.Serializable;

/**
 * Marker interface for network packets exchanged between client and server.
 */
public interface Packet extends Serializable {
    /**
     * Executes the logic associated with this packet in the given context. This method is called when the packet is received and processed, allowing for appropriate actions to be taken based on the packet's content.
     *
     * @param context the execution context containing state and views primitives
     */
    void execute(PacketHandlerContext context);
}

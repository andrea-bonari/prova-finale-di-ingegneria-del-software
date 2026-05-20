package it.polimi.ingsw.Network.common.packets;

import java.io.Serializable;

/**
 * Marker interface for network packets exchanged between client and server.
 */
public interface Packet extends Serializable {
    void execute(PacketHandlerContext context);
}

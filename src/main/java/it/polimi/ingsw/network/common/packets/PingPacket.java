package it.polimi.ingsw.network.common.packets;

/**
 * Packet used for testing the connection between client and server. It serves as a simple "ping" message to verify that the communication channel is active and responsive. The PingPacket does not carry any additional data or require any specific execution logic on the client side.
 */
public class PingPacket implements Packet {

    /**
     * {@inheritDoc}
     * This packet does not require any specific execution logic on the client side, as it serves primarily as a test message to verify the connection. The client can use this packet to confirm that the communication channel with the server is active and responsive.
     */
    @Override
    public void execute(PacketHandlerContext context) {
    }
}

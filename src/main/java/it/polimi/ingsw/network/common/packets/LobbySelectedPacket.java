package it.polimi.ingsw.network.common.packets;

/**
 * Packet sent to the client to confirm that the player has successfully joined a lobby. This packet serves as a notification for the client to transition to the lobby interface or update its state accordingly.
 */
public class LobbySelectedPacket implements Packet {
    /**
     * Constructs a new LobbySelectedPacket indicating that the player has successfully joined a lobby. This packet is sent to the client to confirm the lobby selection and transition to the lobby interface.
     */
    public LobbySelectedPacket() {
    }

    /**
     * {@inheritDoc}<p>
     * This packet does not require any specific execution logic on the client side, as it serves primarily as a confirmation of lobby selection. The client can use this packet to transition to the lobby interface or update its state accordingly.
     *
     * @param context the execution context containing state and views primitives
     */
    @Override
    public void execute(PacketHandlerContext context) {
    }
}

package it.polimi.ingsw.Network.common.packets;

public class ErrorPacket implements Packet {

    private final String error;

    public ErrorPacket(String error) {
        this.error = error;
    }

    @Override
    public void execute(PacketHandlerContext context) {
        context.showError(error);
    }

}

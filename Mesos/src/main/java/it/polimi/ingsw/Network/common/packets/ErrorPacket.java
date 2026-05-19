package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.WinnersDTO;

public class ErrorPacket implements Packet {

    String error;

    public ErrorPacket(String error) {
        this.error = error;
    }

    @Override
    public void execute(PacketHandlerContext context) {
        context.showError(error);
    }

}

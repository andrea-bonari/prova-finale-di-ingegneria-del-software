package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.WinnersDTO;

public class EndGamePacket implements Packet {

    private static WinnersDTO dto;

    public EndGamePacket(WinnersDTO dto) {
        this.dto = dto;
    }

    @Override
    public void execute(PacketHandlerContext context) {
        context.onEndGame(dto);
    }

}

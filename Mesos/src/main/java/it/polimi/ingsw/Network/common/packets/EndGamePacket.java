package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.LeaderBoardDTO;

public class EndGamePacket implements Packet {

    private final LeaderBoardDTO dto;

    public EndGamePacket(LeaderBoardDTO dto) {
        this.dto = dto;
    }

    @Override
    public void execute(PacketHandlerContext context) {
        context.onEndGame(dto);
    }

}

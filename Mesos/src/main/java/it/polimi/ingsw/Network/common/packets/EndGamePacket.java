package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.DatabaseDTO;
import it.polimi.ingsw.DTOs.LeaderBoardDTO;

public class EndGamePacket implements Packet {

    private final LeaderBoardDTO dto;
	private final DatabaseDTO DBdto;

    public EndGamePacket(LeaderBoardDTO dto, DatabaseDTO DBdto) {
        this.dto = dto;
		this.DBdto=DBdto;
    }

    @Override
    public void execute(PacketHandlerContext context) {
        context.onEndGame(dto, DBdto);
    }
}

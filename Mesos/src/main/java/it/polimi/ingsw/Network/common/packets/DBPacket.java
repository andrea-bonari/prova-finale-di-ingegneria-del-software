package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.DatabaseDTO;

public class DBPacket implements Packet {

    DatabaseDTO dto;

    public DBPacket(DatabaseDTO dto) {
        this.dto = dto;
    }

    @Override
    public void execute(PacketHandlerContext context) {
        context.sendLeaderBoard(dto);
    }
}

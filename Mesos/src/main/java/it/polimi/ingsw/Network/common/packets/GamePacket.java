package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.GameDTO;

public class GamePacket implements Packet {

    private final GameDTO dto;

    public GamePacket(GameDTO dto) {
        this.dto = dto;
    }

    @Override
    public void execute(PacketHandlerContext context) {
        context.onGameUpdate(dto);
    }
}

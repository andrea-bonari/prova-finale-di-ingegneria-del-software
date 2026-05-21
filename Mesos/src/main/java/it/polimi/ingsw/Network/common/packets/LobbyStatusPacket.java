package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.LobbyStatusDTO;

public class LobbyStatusPacket implements Packet {

    private final LobbyStatusDTO dto;

    public LobbyStatusPacket(LobbyStatusDTO dto) {
        this.dto = dto;
    }

    @Override
    public void execute(PacketHandlerContext context) {
        context.updateLobbyStatus(dto);
    }
}

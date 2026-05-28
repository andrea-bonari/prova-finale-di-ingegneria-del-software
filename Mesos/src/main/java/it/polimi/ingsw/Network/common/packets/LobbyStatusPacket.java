package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.LobbyStatusDTO;

public class LobbyStatusPacket implements Packet {

    private final LobbyStatusDTO.LobbyEntryDTO dto;

    public LobbyStatusPacket(LobbyStatusDTO.LobbyEntryDTO dto) {
        this.dto = dto;
    }

    @Override
    public void execute(PacketHandlerContext context) {
        context.updateLobbyStatus(dto);
    }
}

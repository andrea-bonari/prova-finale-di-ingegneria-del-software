package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.LobbyStatusDTO;

import java.util.UUID;

public class InitLobbyPacket implements Packet {

    private final LobbyStatusDTO dto;
    private final UUID id;


    public InitLobbyPacket(LobbyStatusDTO lobbies, UUID id) {
        this.dto = lobbies;
        this.id = id;
    }

    @Override
    public void execute(PacketHandlerContext context) {
        context.askLobbySelection(dto, id);
    }

}

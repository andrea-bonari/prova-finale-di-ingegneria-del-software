package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.LobbyStatusDTO;

import java.util.UUID;

public class InitLobbyPacket implements Packet {

    private final LobbyStatusDTO dto;
    private final UUID id;
	private boolean retry=false;


    public InitLobbyPacket(LobbyStatusDTO lobbies, UUID id, boolean retry) {
        this.dto = lobbies;
        this.id = id;
		this.retry=retry;
    }

    @Override
    public void execute(PacketHandlerContext context) {
		if(retry)
		{
			context.showError("This lobby is full. Please chose another one, or create a new game.");
			context.lobbyListRefresh(dto);
		}
		else
        	context.askLobbySelection(dto, id);
    }
}
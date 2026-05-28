package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.LobbyStatusDTO;

public class LobbyListPacket implements Packet {

	private final LobbyStatusDTO dto;

	public LobbyListPacket(LobbyStatusDTO dto) {
		this.dto = dto;
	}

	@Override
	public void execute(PacketHandlerContext context) {
		context.lobbyListRefresh(dto);
	}
}
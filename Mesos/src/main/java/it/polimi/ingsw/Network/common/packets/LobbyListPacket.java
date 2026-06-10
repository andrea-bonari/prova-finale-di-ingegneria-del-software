package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.LobbyStatusDTO;

/**
 * Packet containing the global list and state of all active game lobbies on the server.
 */
public class LobbyListPacket implements Packet {

	private final LobbyStatusDTO dto;

	public LobbyListPacket(LobbyStatusDTO dto) {
		this.dto=dto;
	}

	/**
	 * {@inheritDoc}<p>
	 * Instruct the view to refresh and display the update list of available lobbies.
	 * @param context the execution context containing state and views primitives
	 */
	@Override
	public void execute(PacketHandlerContext context) {
		context.getView().askLobbySelection(context.getSession(), dto);
	}
}
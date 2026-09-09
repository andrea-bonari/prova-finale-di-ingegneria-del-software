package it.polimi.ingsw.network.common.packets;

import it.polimi.ingsw.dtos.LobbyStatusDTO;

/**
 * Packet containing a real-time update for a single specific game lobby.
 */
public class LobbyStatusPacket implements Packet {

    private final LobbyStatusDTO.LobbyEntryDTO dto;

    /**
     * Constructs a new LobbyStatusPacket with the specified lobby entry data transfer object.
     *
     * @param dto the lobby entry data transfer object containing the state of a specific game lobby
     */
    public LobbyStatusPacket(LobbyStatusDTO.LobbyEntryDTO dto) {
        this.dto = dto;
    }

    /**
     * {@inheritDoc}<p>
     * Notifies the view of the specific state change within the waiting room.
     *
     * @param context the execution context containing state and views primitives
     */
    @Override
    public void execute(PacketHandlerContext context) {
        context.getView().updateLobbyStatus(dto);
    }
}

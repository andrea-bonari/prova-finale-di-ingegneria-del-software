package it.polimi.ingsw.network.common.packets;

import it.polimi.ingsw.dtos.LobbyStatusDTO;

/**
 * Packet containing the global list and state of all active game lobbies on the server.
 */
public class LobbyListPacket implements Packet {

    private final LobbyStatusDTO dto;

    /**
     * Constructs a new LobbyListPacket with the specified lobby status data transfer object.
     *
     * @param dto the lobby status data transfer object containing the list and state of all active game lobbies
     */
    public LobbyListPacket(LobbyStatusDTO dto) {
        this.dto = dto;
    }

    /**
     * {@inheritDoc}<p>
     * Instruct the view to refresh and display the update list of available lobbies.
     *
     * @param context the execution context containing state and views primitives
     */
    @Override
    public void execute(PacketHandlerContext context) {
        context.getView().askLobbySelection(context.getSession(), dto);
    }
}
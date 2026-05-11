package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.View.ViewInterface;

/**
 * Packet carrying a serializable DTO from server to client.
 */
public class GamePacket implements Packet {
    private final GameDTO dto;

    /**
     * Wraps the provided DTO for transport.
     *
     * @param dto serializable data transfer object
     */
    public GamePacket(GameDTO dto) {
        this.dto = dto;
    }

    /**
     * Returns the wrapped DTO.
     *
     * @return payload DTO
     */
    public GameDTO getDto() {
        return dto;
    }

    @Override
    public void execute(ViewInterface handler) {
        handler.update(dto);
    }
}

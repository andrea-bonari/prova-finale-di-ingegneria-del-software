package it.polimi.ingsw.dtos;

import java.io.Serializable;
import java.util.List;

/**
 * DTO representing the database of players and their prestige points.
 *
 * @param entries List of {@link DatabaseEntryDTO} representing the players and their prestige points.
 */
public record DatabaseDTO(List<DatabaseEntryDTO> entries) implements Serializable {

    /**
     * DTO representing a single entry in the database, containing the player's position, nickname, and prestige points.
     *
     * @param position The position of the player in the database.
     * @param nickname The nickname of the player.
     * @param prestige The prestige points of the player.
     */
    public record DatabaseEntryDTO(
            int position,
            String nickname,
            int prestige
    ) implements Serializable {
    }
}

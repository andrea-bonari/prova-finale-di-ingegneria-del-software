package it.polimi.ingsw.dtos;

import java.io.Serializable;
import java.util.List;

/**
 * Data Transfer Object representing a snapshot of a player's data.
 *
 * @param id          the player's ID
 * @param nickname    the player's nickname
 * @param food        the amount of food the player has
 * @param prestige    the player's prestige points
 * @param isConnected the player connection status
 * @param tribe       list of card IDs representing the player's tribe
 */
public record PlayerDTO(String id,
                        String nickname,
                        int food,
                        int prestige,
                        boolean isConnected,
                        List<String> tribe) implements Serializable {
}
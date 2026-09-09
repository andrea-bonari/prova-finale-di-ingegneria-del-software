package it.polimi.ingsw.dtos;

import java.io.Serializable;
import java.util.List;

/**
 * DTO representing the leaderboard of players in the game.
 *
 * @param entries List of {@link LeaderBoardEntryDTO} representing the players and their positions, nicknames, prestige points, and food amounts.
 */
public record LeaderBoardDTO(List<LeaderBoardEntryDTO> entries) implements Serializable {
    /**
     * DTO representing a single entry in the leaderboard, containing the player's position, nickname, prestige points, and food amount.
     *
     * @param position       The position of the player in the leaderboard.
     * @param nickname       The nickname of the player.
     * @param prestigePoints The prestige points of the player.
     * @param food           The food amount of the player.
     */
    public record LeaderBoardEntryDTO(int position,
                                      String nickname,
                                      int prestigePoints,
                                      int food) implements Serializable {
    }
}

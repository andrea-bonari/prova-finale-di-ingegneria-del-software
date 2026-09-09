package it.polimi.ingsw.dtos;

import it.polimi.ingsw.model.cards.OfferCard;
import it.polimi.ingsw.model.cards.TurnOrderCard;
import it.polimi.ingsw.model.Game;

import java.io.Serializable;
import java.util.List;

/**
 * Data Transfer Object representing a snapshot of the {@link Game} state.
 *
 * @param gameState     the current state of the game
 * @param round         the current round number
 * @param era           the current era of the game
 * @param turnOrderCard snapshot of the {@link TurnOrderCard}, including slot occupancy and bonuses
 * @param path          list of {@link OfferCardDTO} representing the path; the building effect (onEndRound) is a custom {@link OfferCard} in the last position
 * @param upperRow      list of card IDs representing the upper row of the board
 * @param lowerRow      list of card IDs representing the lower row of the board
 * @param turnOrder     list of players' IDs in turn order
 * @param players       list of {@link PlayerDTO}; the first player is the current one
 */
public record GameDTO(String gameState,
                      int round,
                      int era,
                      TurnOrderCardDTO turnOrderCard,
                      List<OfferCardDTO> path,
                      List<String> upperRow,
                      List<String> lowerRow,
                      List<String> turnOrder,
                      List<PlayerDTO> players) implements Serializable {
    /**
     * Counts the number of connected players in the game.
     *
     * @return the number of connected players
     */
    public int connectedPlayers() {
        return (int) players.stream().filter(PlayerDTO::isConnected).count();
    }
}
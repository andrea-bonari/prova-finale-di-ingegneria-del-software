package it.polimi.ingsw.View.GUI.Utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.DTOs.PlayerDTO;

/**
 * Utility class to calculate the difference between two GameDTOs and extract the relevant information for the GUI to update the board accordingly. This is necessary because the GameDTO only contains the current state of the game, and not the actions that led to that state, so we need to compare the old and new DTOs to understand what changed and how to animate it on the board.
 */
public class GameDTODiff {
    private final HashMap<String, Integer> totemMovesToOfferCard;
    private final HashMap<String, Integer> totemMovesToTurnOrderCard;
    private final HashMap<String, String> cardsTakenFromOffer; // card ID -> player ID
    private final List<String> discardedCards;
    private final List<String> cardsAddedToUpper; // list of card IDs added to offer
    private final List<String> cardsMovedToLower;
    private final List<String> cardsAddedToLower;
    private final List<PlayerDTO> playerDTO;
    private final String newTurnPlayerID;


    public GameDTODiff(GameDTO oldDTO, GameDTO newDTO) {
        this.totemMovesToOfferCard = new HashMap<>();
        this.totemMovesToTurnOrderCard = new HashMap<>();
        this.cardsTakenFromOffer = new HashMap<>();
        this.newTurnPlayerID = newDTO.turnOrder().get(0);
        this.playerDTO = newDTO.players();

        if(oldDTO == null) {
            this.cardsAddedToUpper = newDTO.upperRow();
            this.cardsMovedToLower = List.of();
            this.cardsAddedToLower = newDTO.lowerRow();
            this.discardedCards = List.of();
            
            this.totemMovesToOfferCard.putAll(
                newDTO.players().stream()
                    .filter(player -> newDTO.path().stream()
                        .map(OfferCardDTO::occupantID)
                        .anyMatch(id -> player.id().equals(id)))
                    .collect(Collectors.toMap(
                        PlayerDTO::id,
                        player -> IntStream.range(0, newDTO.path().size())
                            .filter(i -> player.id().equals(newDTO.path().get(i).occupantID()))
                            .findFirst()
                            .orElse(-1)
                    ))
            );

            this.totemMovesToTurnOrderCard.putAll(
                newDTO.players().stream()
                    .filter(player -> newDTO.turnOrderCard().slots().contains(player.id()))
                    .collect(Collectors.toMap(
                        PlayerDTO::id,
                        player -> IntStream.range(0, newDTO.turnOrderCard().slots().size())
                            .filter(i -> player.id().equals(newDTO.turnOrderCard().slots().get(i)))
                            .findFirst()
                            .orElse(-1)
                    ))
            );

            return;
        }

        this.cardsAddedToLower = List.of();

        this.cardsAddedToUpper = newDTO.upperRow().stream()
            .filter(card -> !oldDTO.upperRow().contains(card))
            .toList();

        this.cardsMovedToLower = oldDTO.upperRow().stream()
            .filter(card -> newDTO.lowerRow().contains(card))
            .toList();

        this.totemMovesToOfferCard.putAll(
            oldDTO.players().stream()
                .filter(player -> oldDTO.turnOrderCard().slots().contains(player.id()))
                .filter(player -> newDTO.path().stream()
                    .map(OfferCardDTO::occupantID)
                    .anyMatch(id -> player.id().equals(id)))   // null-safe: String.equals(null) == false
                .collect(Collectors.toMap(
                    PlayerDTO::id,
                    player -> IntStream.range(0, newDTO.path().size())
                        .filter(i -> player.id().equals(newDTO.path().get(i).occupantID())) // flipped
                        .findFirst()
                        .orElse(-1)
                ))
        );

        this.totemMovesToTurnOrderCard.putAll(
            oldDTO.players().stream()
                .filter(player -> oldDTO.path().stream()
                    .map(OfferCardDTO::occupantID)
                    .anyMatch(id -> player.id().equals(id)))   // null-safe
                .filter(player -> newDTO.turnOrderCard().slots().contains(player.id()))
                .collect(Collectors.toMap(
                    PlayerDTO::id,
                    player -> IntStream.range(0, newDTO.turnOrderCard().slots().size())
                        .filter(i -> player.id().equals(newDTO.turnOrderCard().slots().get(i))) // flipped
                        .findFirst()
                        .orElse(-1)
                ))
        );

        this.cardsTakenFromOffer.putAll(
            Stream.concat(
                    oldDTO.lowerRow().stream().filter(card -> !newDTO.lowerRow().contains(card)),
                    oldDTO.upperRow().stream().filter(card -> !newDTO.upperRow().contains(card) && !newDTO.lowerRow().contains(card))
                )
                .collect(Collectors.toMap(
                    card -> card,
                    card -> newDTO.players().stream()
                        .filter(p -> p.tribe().contains(card))
                        .map(PlayerDTO::id)
                        .findFirst()
                        .orElse(null)
                ))
        );

        this.discardedCards = cardsTakenFromOffer.entrySet().stream()
            .filter(entry -> entry.getValue() == null)
            .map(Map.Entry::getKey)
            .toList();

        this.cardsTakenFromOffer.entrySet().removeIf(entry -> entry.getValue() == null);
    }

    /**
     * @return Maps player IDs that moved their totem from the Turn Order Card to the Offer Card to the index of the offer card they moved to, or -1 if they were removed from the offer card
     */
    public HashMap<String, Integer> getTotemMovesToOfferCard() {
        return totemMovesToOfferCard;
    }

    /**
     * @return Maps player IDs that moved their totem from the Offer Card to the Turn Order Card to the index of the turn order slot they moved to, or -1 if they were removed from the turn order card
     */
    public HashMap<String, Integer> getTotemMovesToTurnOrderCard() {
        return totemMovesToTurnOrderCard;
    }

    /**
     * @return Maps card IDs taken from the offer to the player ID that took them
     */
    public HashMap<String, String> getCardsTakenFromOffer() {
        return cardsTakenFromOffer;
    }

    /**
     * @return List of card IDs added to the upper row from the deck
     */
    public List<String> getCardsAddedToUpper() {
        return cardsAddedToUpper;
    }

    /**
     * @return List of card IDs moved from the upper row to the lower row
     */
    public List<String> getCardsMovedToLower() {
        return cardsMovedToLower;
    }

    /**
     * @return The new player DTOs after the update, in the same order as the new GameDTO
     */
    public List<PlayerDTO> getPlayerDTO() {
        return playerDTO;
    }

    /**
     * @return The ID of the player whose turn it is after the update, or null if it's the same player's turn
     */
    public String getNewTurnPlayerID() {
        return newTurnPlayerID;
    }

    /**
     * @return List of card IDs that were discarded
     */
    public List<String> getDiscardedCards() {
        return discardedCards;
    }

    /**
     * @return List of card IDs added to the lower row from the deck (should only contain cards if it's the first update)
     */
    public List<String> getCardsAddedToLower() {
        return cardsAddedToLower;
    }
}

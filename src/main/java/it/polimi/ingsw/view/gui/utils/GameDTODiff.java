package it.polimi.ingsw.view.gui.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import it.polimi.ingsw.dtos.GameDTO;
import it.polimi.ingsw.dtos.OfferCardDTO;
import it.polimi.ingsw.dtos.PlayerDTO;

/**
 * Utility class to calculate the difference between two GameDTOs and extract
 * the relevant information for the GUI to update the board accordingly. This is
 * necessary because the GameDTO only contains the current state of the game,
 * and not the actions that led to that state, so we need to compare the old and
 * new DTOs to understand what changed and how to animate it on the board.
 */
public class GameDTODiff {
    private final HashMap<String, Integer> totemMovesToOfferCard;
    private final HashMap<String, Integer> totemMovesToTurnOrderCard;
    private final HashMap<String, String> cardsTakenFromOffer;
    private final List<String> discardedCards;
    private final List<String> cardsAddedToUpper;
    private final List<String> cardsMovedToLower;
    private final List<String> cardsAddedToLower;
    private final List<PlayerDTO> playerDTO;
    private final String newTurnPlayerID;
    private final String eraCardName;

    public GameDTODiff(GameDTO oldDTO, GameDTO newDTO) {
        this.totemMovesToOfferCard = new HashMap<>();
        this.totemMovesToTurnOrderCard = new HashMap<>();
        this.cardsTakenFromOffer = new HashMap<>();
        this.newTurnPlayerID = newDTO.turnOrder().isEmpty() ? null : newDTO.turnOrder().get(0);
        this.playerDTO = newDTO.players();
        this.eraCardName = newDTO.round() == 10 ? "3_final" : String.valueOf(newDTO.era());

        if (oldDTO == null) {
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

        // Only cards that are genuinely new — not previously in either row
        this.cardsAddedToUpper = newDTO.upperRow().stream()
                .filter(card -> !oldDTO.upperRow().contains(card) && !oldDTO.lowerRow().contains(card))
                .toList();

        // Cards that were in the upper row and are now in the lower row
        this.cardsMovedToLower = oldDTO.upperRow().stream()
                .filter(card -> newDTO.lowerRow().contains(card))
                .toList();

        // Totem moves to offer card: any player whose offer card slot changed to a new one
        this.totemMovesToOfferCard.putAll(
                newDTO.players().stream()
                        .filter(player -> {
                            int oldIdx = IntStream.range(0, oldDTO.path().size())
                                    .filter(i -> player.id().equals(oldDTO.path().get(i).occupantID()))
                                    .findFirst().orElse(-1);
                            int newIdx = IntStream.range(0, newDTO.path().size())
                                    .filter(i -> player.id().equals(newDTO.path().get(i).occupantID()))
                                    .findFirst().orElse(-1);
                            // Only include if now on an offer card and position changed
                            return newIdx >= 0 && newIdx != oldIdx;
                        })
                        .collect(Collectors.toMap(
                                PlayerDTO::id,
                                player -> IntStream.range(0, newDTO.path().size())
                                        .filter(i -> player.id().equals(newDTO.path().get(i).occupantID()))
                                        .findFirst()
                                        .orElse(-1)
                        ))
        );

        // Totem moves to turn order card: any player whose turn order slot changed to a new one
        this.totemMovesToTurnOrderCard.putAll(
                newDTO.players().stream()
                        .filter(player -> {
                            int oldIdx = IntStream.range(0, oldDTO.turnOrderCard().slots().size())
                                    .filter(i -> player.id().equals(oldDTO.turnOrderCard().slots().get(i)))
                                    .findFirst().orElse(-1);
                            int newIdx = IntStream.range(0, newDTO.turnOrderCard().slots().size())
                                    .filter(i -> player.id().equals(newDTO.turnOrderCard().slots().get(i)))
                                    .findFirst().orElse(-1);
                            // Only include if now on the turn order card and position changed
                            return newIdx >= 0 && newIdx != oldIdx;
                        })
                        .collect(Collectors.toMap(
                                PlayerDTO::id,
                                player -> IntStream.range(0, newDTO.turnOrderCard().slots().size())
                                        .filter(i -> player.id().equals(newDTO.turnOrderCard().slots().get(i)))
                                        .findFirst()
                                        .orElse(-1)
                        ))
        );

        // Cards removed from either row: determine whether taken by a player or discarded
        Map<String, String> allRemovedCards = new HashMap<>();
        Stream.concat(
                oldDTO.lowerRow().stream().filter(card -> !newDTO.lowerRow().contains(card)),
                oldDTO.upperRow().stream().filter(card -> !newDTO.upperRow().contains(card) && !newDTO.lowerRow().contains(card))
        ).forEach(card -> {
            String takenBy = newDTO.players().stream()
                    .filter(p -> p.tribe().contains(card))
                    .map(PlayerDTO::id)
                    .findFirst()
                    .orElse(null); // null = discarded
            allRemovedCards.put(card, takenBy);
        });

        this.discardedCards = allRemovedCards.entrySet().stream()
                .filter(e -> e.getValue() == null)
                .map(Map.Entry::getKey)
                .toList();

        allRemovedCards.entrySet().removeIf(e -> e.getValue() == null);
        this.cardsTakenFromOffer.putAll(allRemovedCards);
    }

    /**
     * @return Maps player IDs that moved their totem to an offer card to the
     * index of the offer card they moved to
     */
    public HashMap<String, Integer> getTotemMovesToOfferCard() {
        return totemMovesToOfferCard;
    }

    /**
     * @return Maps player IDs that moved their totem to the turn order card to
     * the index of the slot they moved to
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
     * @return The new player DTOs after the update
     */
    public List<PlayerDTO> getPlayerDTO() {
        return playerDTO;
    }

    /**
     * @return The ID of the player whose turn it is, or null if turn order is empty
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
     * @return List of card IDs added to the lower row (only populated on first update)
     */
    public List<String> getCardsAddedToLower() {
        return cardsAddedToLower;
    }

    /**
     * @return The name of the era card
     */
    public String getEraCardName() {
        return eraCardName;
    }
}
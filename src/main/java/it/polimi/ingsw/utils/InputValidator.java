package it.polimi.ingsw.utils;

import it.polimi.ingsw.exceptions.InvalidCardSelectionException;
import it.polimi.ingsw.exceptions.NotEnoughFoodException;
import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.model.cards.TribeCard;
import it.polimi.ingsw.model.Player;

import java.util.List;

/**
 * Utility class providing validation methods for card selections.<p>
 * The validation process simulates the acquisition of the cards on a temporary copy of the
 * {@link Player}, ensuring that all the game rules related to the card acquisition are
 * respected without modifying the actual game state.<p>
 * These methods are typically used before executing a player action in order to detect invalid selections
 * and resources shortages.
 */
public class InputValidator {
    /**
     * Validates a sequence of card selections before applying them to the model.<p>
     * For each selected card, the method verifies that the card exists and isn't an event card.
     * Also simulates food spending and builder discount accumulation in the order the cards
     * are provided, without modifying any game state.
     * The validation is atomic: if any card in the sequence is invalid, an exception is thrown and no state is changed.
     *
     * @param player  the player performing the selection
     * @param cardIDs the IDs of the selected cards
     * @param rows    the cards currently available on the board
     * @throws IllegalArgumentException      if a card ID doesn't correspond to any card in {@code rows}
     * @throws InvalidCardSelectionException if one of the selected cards as an event card
     * @throws NotEnoughFoodException        if the player has insufficient food to acquire the building card
     */
    public static void validate(Player player, List<String> cardIDs, List<Card> rows) {
        Player local = new Player(player);
        for (String cardID : cardIDs) {
            Card card = rows.stream()
                    .filter(c -> c.getId().equals(cardID))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Card not found: " + cardID));

            if (card.isEvent())
                throw new InvalidCardSelectionException("Cannot pick event card: " + cardID);

            local.addToTribe((TribeCard) card);
        }
    }

    /**
     * Validates the acquisition od a single card before applying it to the model.<p>
     * The method create a temporary copy of the specified {@link Player} and simulates the card acquisition without modifying
     * the actual game state. Validation includes checking that the card is not an event and the player can legally
     * add it to their tribe.
     *
     * @param player the player attempting to acquire the card
     * @param card   the card to validate
     * @throws InvalidCardSelectionException if the selected card is an event card
     * @throws NotEnoughFoodException        if the player doesn't have enough food to acquire the building card
     */
    public static void validate(Player player, Card card) {
        Player local = new Player(player);

        if (card.isEvent())
            throw new InvalidCardSelectionException("Cannot pick event card: " + card.getId());

        local.addToTribe((TribeCard) card);
    }
}
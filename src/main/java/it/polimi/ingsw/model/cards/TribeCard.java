package it.polimi.ingsw.model.cards;

import it.polimi.ingsw.model.Player;

import java.util.List;

/**
 * Abstract intermediary classification defining standard player-acquired cards<p>
 * Represents any card type that can be drafted, paid for, and formally added into a player's tribe.
 */
public abstract class TribeCard extends Card {
    /**
     * Standard constructor forwarding information up to the root card layout definitions.
     *
     * @param era the game era classification
     * @param id  the unique identifier string for the card
     */
    public TribeCard(int era, String id) {
        super(era, id);
    }

    /**
     * Safely downcasts the tribe card references down into a localized {@link CharacterCard} list context.
     *
     * @return a {@link List} containing the downstream type character cards, or an empty list by default
     */
    public List<CharacterCard> asCharacter() {
        return List.of();
    }

    /**
     * Safely downcasts the tribe card references down into a localized {@link BuildingCard} list context.
     *
     * @return a {@link List} containing the downstream type building cards, or an empty list by default
     */
    public List<BuildingCard> asBuilding() {
        return List.of();
    }

    /**
     * Gets the printed default baseline prestige points yield score value for this card.
     *
     * @return the default point value, or 0 if unweighted
     */
    public int getPrestigePoint() {
        return 0;
    }

    /**
     * Gets any discount properties toward building acquisition steps.
     *
     * @return the integer value of the cost reduction modification factor, 0 by default
     */
    public int getBuilderDiscount() {
        return 0;
    }

    /**
     * Gets the number of printed ritual icon star modifiers.
     *
     * @return count of ritual elements tracked, 0 by default
     */
    public int getRitualIcons() {
        return 0;
    }

    /**
     * Callback handler hook processed immediately when a player completes the acquisition sequence.
     *
     * @param player the active {@link Player} receiving this card instance into their tribe pool
     */
    public void onAcquire(Player player) {
    }

    /**
     * Gets the food token price parameter required to purchase this card.
     *
     * @return the food price, or 0 by default
     */
    public int getCost() {
        return 0;
    }
}
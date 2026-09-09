package it.polimi.ingsw.model.cards;

import it.polimi.ingsw.model.Player;

/**
 * Represents an offer card placed on the board that allows a player
 * to obtain resources or cards when occupied.<p>
 * Each card can provide:
 * <ul>
 *     <li>A certain amount of food</li>
 *     <li>A choice of cards from the upper row</li>
 *     <li>A choice of cards from the lower row</li>
 * </ul>
 * The card can be occupied by a single player ad time.
 */
public class OfferCard {
    private final char id;
    private final int playersNumber;
    private final int foodAmount;
    private final int upperAmount;
    private final int lowerAmount;
    private Player occupant;

    /**
     * Class constructor
     *
     * @param id            The identifier of the card
     * @param playersNumber the minimum number of players required for this card to be used
     * @param foodAmount    the amount of the food the card give
     * @param upperAmount   the amount of card the player can choose from the upper row
     * @param lowerAmount   the amount of card the player can choose from the lower row
     */
    public OfferCard(char id, int playersNumber, int foodAmount, int upperAmount, int lowerAmount) {
        this.id = id;
        this.playersNumber = playersNumber;
        this.foodAmount = foodAmount;
        this.upperAmount = upperAmount;
        this.lowerAmount = lowerAmount;
        this.occupant = null;
    }

    /**
     * @return the identifier of the card
     */
    public char getId() {
        return id;
    }

    /**
     * @return the player occupying the card, or null if the card is not occupied
     */
    public Player getOccupant() {
        return occupant;
    }

    /**
     * @return the unique identifier string of the player occupying the card, or null if the card is not occupied
     */
    public String getOccupantId() {
        return occupant != null ? occupant.getId() : null;
    }

    /**
     * @return the minimum number of players required for this card to be used
     */
    public int getPlayersNumber() {
        return playersNumber;
    }

    /**
     * @return the amount of food the card gives
     */
    public int getFoodAmount() {
        return foodAmount;
    }

    /**
     * @return the amount of cards the player can choose from the upper row
     */
    public int getUpperAmount() {
        return upperAmount;
    }

    /**
     * @return the amount of cards the player can choose from the lower row
     */
    public int getLowerAmount() {
        return lowerAmount;
    }

    /**
     * @return true if the card is occupied, false otherwise
     */
    public boolean isOccupied() {
        return occupant != null;
    }

    /**
     * Removes the player's totem from this card, making it unoccupied.
     */
    public void removeTotem() {
        this.occupant = null;
    }

    /**
     * Places a player's totem on this card.
     *
     * @param player the player occupying the card
     * @throws IllegalStateException if the card is already occupied
     */
    public void placeTotem(Player player) {
        if (isOccupied())
            throw new IllegalStateException("Card already occupied");
        this.occupant = player;
    }

    /**
     * @return a string representation of the card's effects, describing the resources or cards it provides
     */
    @Override
    public String toString() {
        if (foodAmount > 0) return "This card give " + foodAmount + " of food.";
        if (upperAmount > 0 && lowerAmount > 0)
            return "You can take " + upperAmount + " cards from the upper row and " + lowerAmount + " cards from the lower one.";
        if (upperAmount > 0) return "You can take " + upperAmount + " cards from the upper row.";
        if (lowerAmount > 0) return "You can take " + lowerAmount + " cards from the lower row.";

        return "";
    }
}
package it.polimi.ingsw.client;

import it.polimi.ingsw.model.cards.BuildingCard;
import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.TribeCard;
import it.polimi.ingsw.model.cards.visitors.character.CharacterTypeCollector;
import it.polimi.ingsw.model.Tribe;

import java.util.List;

/**
 * Represent a player in the game.
 */
public class ClientPlayer {
    //general attributes
    private final String id;
    private final String nickname;
    private final Tribe tribe; //deck
    private int food;
    private int prestigePoint;

    /**
     * Class Constructor
     *
     * @param id       The unique identifier of the player.
     * @param nickname The nickname of the player.
     */
    public ClientPlayer(String id, String nickname) {
        this.id = id;
        this.nickname = nickname;
        this.tribe = new Tribe();
        this.food = 0;
        this.prestigePoint = 0;
    }

    /**
     * @return the unique identifier of the player.
     */
    public String getId() {
        return id;
    }

    /**
     * @return the nickname of the player.
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * @return current player's tribe
     */
    public Tribe getTribe() {
        return tribe;
    }

    /**
     * @return current food amount
     */
    public int getFood() {
        return food;
    }

    /**
     * @return current prestige points
     */
    public int getPrestigePoint() {
        return prestigePoint;
    }

    /**
     * Sets the food amount.
     *
     * @param food new food value
     */
    public void setFood(int food) {
        this.food = food;
    }

    /**
     * Sets the prestige points.
     *
     * @param prestigePoint new prestige value
     */
    public void setPrestigePoint(int prestigePoint) {
        this.prestigePoint = prestigePoint;
    }

    /**
     * Spends food from the player.
     *
     * @param amount amount to spend (must be non-negative and available)
     * @throws IllegalArgumentException if amount is negative or insufficient food
     */
    public void spendFood(int amount) throws IllegalArgumentException {
        if (amount < 0)
            throw new IllegalArgumentException("Food amount must be a positive number");
        if (food < amount)
            throw new IllegalArgumentException("Not enough food");
        food -= amount;
    }

    //tribe methods

    /**
     * Count characters of a given type in the player's tribe.
     *
     * @param collector the {@link CharacterTypeCollector} to count all objects of the same type
     * @return number of matching characters
     */
    public int countCharacter(CharacterTypeCollector collector) {
        return tribe.countCharacterType(collector);
    }

    /**
     * @return total number of {@link CharacterCard} in the tribe
     */
    public int getTotalCharacter() {
        return tribe.getCharacters().size();
    }

    /**
     * Adds a card to the player's tribe and trigger related {@code onAcquire} effects.<p>
     * This includes:
     * <ul>
     *     <li>Card acquisition effect</li>
     *     <li>If the card is a {@link BuildingCard} deducts its cost considering any builder discounts</li>
     * </ul>
     *
     * @param card the {@link TribeCard} to add
     */
    public void addToTribe(TribeCard card) {
        tribe.addCard(card);
    }

    /**
     * @return list of {@link BuildingCard} owned by the player
     */
    public List<BuildingCard> getBuildings() {
        return tribe.getBuildings();
    }
}
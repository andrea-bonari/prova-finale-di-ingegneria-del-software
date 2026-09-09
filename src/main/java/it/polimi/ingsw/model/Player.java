package it.polimi.ingsw.model;

import it.polimi.ingsw.exceptions.NotEnoughFoodException;
import it.polimi.ingsw.model.cards.BuildingCard;
import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.TribeCard;
import it.polimi.ingsw.model.cards.visitors.character.CharacterTypeCollector;

import java.util.List;

/**
 * Represent a player in the game.
 */
public class Player {
    //general attributes
    private final String id;
    private final String nickname;
    private final Tribe tribe; //deck
    private int food;
    private int prestigePoint;
    public boolean connected = true;

    //only for the sustenance event
    private int sustenanceDiscount = 0;

    public int getSustenanceDiscount() {
        return sustenanceDiscount;
    }

    public void setSustenanceDiscount(int amount) {
        this.sustenanceDiscount = amount;
    }

    //only for the shaman event
    private boolean shamanPenaltyImmune = false;
    private boolean shamanDoublePP = false;
    private int bonusShamanIcons = 0;

    /**
     * @return true if the player is immune to shaman penalties, false otherwise
     */
    public boolean hasShamanPenaltyImmune() {
        return shamanPenaltyImmune;
    }

    /**
     * Sets the player's immunity to shaman penalties.
     *
     * @param shamanPenaltyImmune true to grant immunity, false to remove it
     */
    public void setShamanPenaltyImmune(boolean shamanPenaltyImmune) {
        this.shamanPenaltyImmune = shamanPenaltyImmune;
    }

    /**
     * @return true if the player has the shaman double prestige points effect, false otherwise
     */
    public boolean hasShamanDoublePP() {
        return shamanDoublePP;
    }

    /**
     * Sets the player's shaman double prestige points effect.
     *
     * @param shamanDoublePP true to enable double prestige points, false to disable it
     */
    public void setShamanDoublePP(boolean shamanDoublePP) {
        this.shamanDoublePP = shamanDoublePP;
    }

    /**
     * @return the bonus shaman icons granted to the player
     */
    public int getBonusShamanIcons() {
        return bonusShamanIcons;
    }

    /**
     * @param amount the new amount of bonus shaman icons to set for the player
     */
    public void setBonusShamanIcons(int amount) {
        this.bonusShamanIcons = amount;
    }


    /**
     * Constructs a new Player instance with the specified identifier and nickname, initializing the player's tribe, food, and prestige points.
     *
     * @param id       the unique identifier of the player
     * @param nickname the display nickname of the player
     */
    public Player(String id, String nickname) {
        this.id = id;
        this.nickname = nickname;
        this.tribe = new Tribe();
        this.food = 0;
        this.prestigePoint = 0;
    }

    /**
     * @return the unique identifier of the player
     */
    public String getId() {
        return id;
    }

    /**
     * @return the display nickname of the player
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
     * Adds food to the player.
     *
     * @param amount amount of food to add (must be non-negative)
     * @throws IllegalArgumentException if amount is negative
     */
    public void addFood(int amount) {
        if (amount < 0)
            throw new IllegalArgumentException();
        food += amount;
    }

    /**
     * Spends food from the player.
     *
     * @param amount amount to spend (must be non-negative and available)
     * @throws IllegalArgumentException if amount is negative
     * @throws NotEnoughFoodException   if the player has insufficient food
     */
    public void spendFood(int amount) {
        if (amount < 0)
            throw new IllegalArgumentException("Food amount must be a positive number");
        if (food < amount)
            throw new NotEnoughFoodException("Not enough food");
        food -= amount;
    }

    /**
     * Spends up to a given amount of food.
     *
     * @param amount maximum amount to spend
     * @return actual amount spent
     */
    public int spendFoodUpTo(int amount) {
        if (amount < 0)
            throw new IllegalArgumentException("Food amount must be a positive number");

        int paid = Math.min(food, amount);
        food -= paid;

        return paid;
    }

    /**
     * Decreases the prestige points.
     *
     * @param amount amount to subtract
     */
    public void losePrestige(int amount) {
        prestigePoint -= amount;
    }

    /**
     * Increases the prestige points.
     *
     * @param amount amount to add
     */
    public void addPrestige(int amount) {
        prestigePoint += amount;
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
     * @return total builder discount from the tribe
     */
    public int getTotalBuilderDiscount() {
        return tribe.getBuilderDiscount();
    }

    /**
     * @return total shaman icons from the tribe
     */
    public int getTotalShamanIcons() {
        return tribe.getTotalShamanIcons();
    }

    /**
     * Calculate and updates the final score of the player.<p>
     * This include
     * <ul>
     *     <li>Score from the {@link Tribe}</li>
     *     <li>End-game effects of all {@link BuildingCard}</li>
     * </ul>
     */
    public void calculateFinalScore() {
        prestigePoint += tribe.calculateScore();

        //Building cards effect
        tribe.getBuildings().forEach(b -> b.getEffect()
                .onEndGame(this));
    }

    /**
     * Adds a card to the player's tribe and trigger related {@code onAcquire} effects.<p>
     * This includes:
     * <ul>
     *     <li>Card acquisition effect</li>
     *     <li>If the card is a {@link BuildingCard} deducts its cost considering any builder discounts</li>
     *     <li>Triggering building {@code onCharacterAdded} effects on character addition</li>
     * </ul>
     *
     * @param card the {@link TribeCard} to add
     * @throws NotEnoughFoodException if the player has insufficient food
     */
    public void addToTribe(TribeCard card) {
        if (card.isBuilding()) {
            spendFood(Math.max(0, card.getCost() - getTotalBuilderDiscount()));
            tribe.addCard(card);
            card.onAcquire(this);
        } else {
            tribe.addCard(card);
            card.onAcquire(this);
            tribe.getBuildings().forEach(b -> b.getEffect().onCharacterAdded(this, card.asCharacter().getFirst()));
        }
    }

    /**
     * @return list of {@link BuildingCard} owned by the player
     */
    public List<BuildingCard> getBuildings() {
        return tribe.getBuildings();
    }

    /**
     * @param player the player to compare with
     * @return true if both players have the same id and nickname, false otherwise
     */
    public boolean equals(Player player) {
        return this.id.equals(player.getId()) && this.nickname.equals(player.getNickname());
    }

    /**
     * Copy constructor for input validation
     *
     * @param source the player to copy
     */
    public Player(Player source) {
        this.id = source.id;
        this.nickname = source.nickname;
        this.food = source.food;
        this.prestigePoint = source.prestigePoint;
        this.sustenanceDiscount = source.sustenanceDiscount;
        this.shamanPenaltyImmune = source.shamanPenaltyImmune;
        this.shamanDoublePP = source.shamanDoublePP;
        this.bonusShamanIcons = source.bonusShamanIcons;
        this.tribe = new Tribe(source.tribe);
        this.connected = source.connected;
    }
}
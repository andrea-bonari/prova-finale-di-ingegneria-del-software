package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.Model.Player;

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
public class OfferCard
{
	private final char id;
	private final int playersNumber;
	private final int foodAmount;
	private final int upperAmount;
	private final int lowerAmount;
	private Player occupant;

	/**
	 * Class constructor
	 * @param id The identifier of the card
	 * @param playersNumber the minimum number of players required for this card to be used
	 * @param foodAmount the amount of the food the card give
	 * @param upperAmount the amount of card the player can choose from the upper row
	 * @param lowerAmount the amount of card the player can choose from the lower row
	 */
	public OfferCard(char id, int playersNumber, int foodAmount, int upperAmount, int lowerAmount)
	{
		this.id=id;
		this.playersNumber=playersNumber;
		this.foodAmount=foodAmount;
		this.upperAmount=upperAmount;
		this.lowerAmount=lowerAmount;
		this.occupant=null;
	}

	public char getId() {return id;}
	public Player getOccupant() {return occupant;}
	public int getPlayersNumber() {return playersNumber;}
	public boolean isOccupied() {return occupant!=null;}
	public void removeTotem() {this.occupant=null;}

	/**
	 * Places a player's totem on this card.
	 * @param player the player occupying the card
	 * @throws IllegalStateException if the card is already occupied
	 */
	public void placeTotem(Player player)
	{
		if(isOccupied())
			throw new IllegalStateException("Card already occupied");
		this.occupant=player;
	}

	/**
	 * Grants the food associated with this card to the occupying player.<p>
	 * This effect is applied only if the card is occupied
	 */
	public void instantFood()
	{
		if(isOccupied())
			occupant.addFood(foodAmount);
	}

	/**
	 * Returns the number of cards that can be selected from the upper and lower rows.
	 * @return an array where:
	 * <ul>
	 *     <li>index 0=upper row amount</li>
	 *     <li>index 1=lower row amount</li>
	 * </ul>
	 */
	public int[] getCardsAmount()
	{
		return new int[]{upperAmount, lowerAmount};
	}
}
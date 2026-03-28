package it.polimi.ingsw.Model.Cards.Character;

import it.polimi.ingsw.Model.Enums.CharacterType;
import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;
/**
 * Class defining the builder character card
 */
public class BuilderCard extends CharacterCard
{
	private final int discount;
	private final int prestigePoint;
	/**
	 * Class constructor
	 * @param era Card's era
	 * @param name Card's name
	 * @param playersNumber the minimum number of players this card can be played with
	 * @param discount the card's discount when a player picks a building
	 * @param prestigePoint point of the card
	 */
	public BuilderCard(int era, String name, int playersNumber, int discount, int prestigePoint)
	{
		super(era, name, CharacterType.BUILDER, playersNumber);
		this.discount=discount;
		this.prestigePoint=prestigePoint;
	}

	public int getDiscount() {return discount;}
	public int getPrestigePoint() {return prestigePoint;}

	@Override
	public void onAddedToTribe(Game game, Player player) {} //no effects when added to the player's deck

	@Override
	public String toString()
	{
		return super.toString()+", discount: "+discount+", PP: "+prestigePoint+".";
	}
}
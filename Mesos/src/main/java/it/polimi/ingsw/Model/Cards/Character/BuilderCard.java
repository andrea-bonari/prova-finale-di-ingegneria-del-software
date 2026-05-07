package it.polimi.ingsw.Model.Cards.Character;

import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;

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
	 * @param id Card's id
	 * @param playersNumber the minimum number of players this card can be played with
	 * @param discount the card's discount when a player picks a building
	 * @param prestigePoint point of the card
	 */
	public BuilderCard(int era, String id, int playersNumber, int discount, int prestigePoint)
	{
		super(era, id, playersNumber);
		this.discount=discount;
		this.prestigePoint=prestigePoint;
	}

	@Override
	public int getBuilderDiscount() {return discount;}

	@Override
	public int getPrestigePoint() {return prestigePoint;}

	@Override
	public String toString()
	{
		return super.toString()+", discount: "+discount+", PP: "+prestigePoint+".";
	}

    @Override
    public void accept(CharacterCardVisitor visitor) {
        visitor.visit(this);
    }
}
package it.polimi.ingsw.Model.Cards.Character;

import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;

/**
 * Class defining the Gathered character card
 */
public class GathererCard extends CharacterCard
{
	/**
	 * Class constructor
	 * @param era Card's era
	 * @param id Card's id
	 * @param playersNumber the minimum number of players this card can be played with
	 */
	public GathererCard(int era, String id, int playersNumber)
	{
		super(era, id, playersNumber);
	}

	@Override
	public String toString()
	{
		return super.toString()+".";
	}

    @Override
    public void accept(CharacterCardVisitor visitor) {
        visitor.visit(this);
    }
}
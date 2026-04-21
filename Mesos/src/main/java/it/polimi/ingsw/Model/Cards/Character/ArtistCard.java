package it.polimi.ingsw.Model.Cards.Character;

import it.polimi.ingsw.Enums.CharacterType;
import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;

/**
 * Class defining the artist character card
 */
public class ArtistCard extends CharacterCard
{
	/**
	 * @param era Card's era
	 * @param name Card's name
	 * @param playersNumber the minimum number of players this card can be played with
	 */
	public ArtistCard(int era, String name, int playersNumber)
	{
		super(era, name, CharacterType.ARTIST, playersNumber);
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
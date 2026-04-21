package it.polimi.ingsw.Model.Cards.Character;

import it.polimi.ingsw.Enums.CharacterType;
import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;

/**
 * Class defining the shaman character card
 */
public class ShamanCard extends CharacterCard
{
	private final int ritualIcons;

	/**
	 * Class constructor
	 * @param era Card's era
	 * @param name Card's name
	 * @param playersNumber the minimum number of players this card can be played with
	 * @param ritualIcons the number of ritual icons of the shaman card
	 */
	public ShamanCard(int era, String name, int playersNumber, int ritualIcons)
	{
		super(era, name, CharacterType.SHAMAN, playersNumber);
		this.ritualIcons=ritualIcons;
	}

	public int getRitualIcons() {return ritualIcons;}

	@Override
	public String toString()
	{
		return super.toString()+", ritual icons: "+ritualIcons+".";
	}

    @Override
    public void accept(CharacterCardVisitor visitor) {
        visitor.visit(this);
    }
}
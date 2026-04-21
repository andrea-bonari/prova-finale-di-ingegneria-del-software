package it.polimi.ingsw.Model.Cards.Character;

import it.polimi.ingsw.Enums.CharacterType;
import it.polimi.ingsw.Enums.InventorIconType;
import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;

/**
 * Class defining the inventor character card
 */

public class InventorCard extends CharacterCard
{
	private final InventorIconType inventionIcon;

    /**
     * Class constructor
     * @param era Card's era
     * @param name Card's name
     * @param playersNumber the minimum number of players this card can be played with
     * @param inventionIcon the icon type
     */
    public InventorCard(int era, String name, int playersNumber, InventorIconType inventionIcon)
	{
        super(era, name, CharacterType.INVENTOR, playersNumber);
        this.inventionIcon=inventionIcon;
    }

    public InventorIconType getInventionIcon() {return inventionIcon;}

	@Override
	public String toString()
	{
		return super.toString()+", invention: "+inventionIcon+".";
	}

    @Override
    public void accept(CharacterCardVisitor visitor) {
        visitor.visit(this);
    }
}
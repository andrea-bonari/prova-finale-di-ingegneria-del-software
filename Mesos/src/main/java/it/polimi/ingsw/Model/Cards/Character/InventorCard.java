package it.polimi.ingsw.Model.Cards.Character;

import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;

/**
 * Class defining the inventor character card
 */

public class InventorCard extends CharacterCard
{
	private final InventorIconType inventionIcon;

	public enum InventorIconType
	{
		BOAT,
		ARROW,
		HOOK,
		NECKLACE,
		BOWL,
		ROPE,
		DOLL,
		FLUTE,
		LEATHER,
		BREAD
	}

    /**
     * Class constructor
     * @param era Card's era
     * @param id Card's id
     * @param playersNumber the minimum number of players this card can be played with
     * @param inventionIcon the icon type
     */
    public InventorCard(int era, String id, int playersNumber, InventorIconType inventionIcon)
	{
        super(era, id, playersNumber);
        this.inventionIcon=inventionIcon;
    }

    public InventorCard.InventorIconType getInventionIcon() {return inventionIcon;}

	@Override
	public String toString()
	{
		return "INVENTOR, invention: "+inventionIcon+".";
	}

    @Override
    public void accept(CharacterCardVisitor visitor) {
        visitor.visit(this);
    }
}
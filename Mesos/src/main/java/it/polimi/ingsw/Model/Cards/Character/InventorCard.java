package it.polimi.ingsw.Model.Cards.Character;

import java.util.List;
import java.util.Random;

import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;
import it.polimi.ingsw.View.GUI.GUICommons;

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

	@Override
	public List<String> getTexturePaths() {
		int variant = new Random(getId().hashCode()).nextInt(2) + 1;
		
		return List.of(
			GUICommons.url("proprietary/cards_fronts/inventor_%d.png", variant),
			GUICommons.url("proprietary/cards_fronts/card_wrapper_bls_trl.png"),
			GUICommons.url("proprietary/cards_details/inventor_icons_%s.png", inventionIcon.toString().toLowerCase())
		);
	}

	@Override
	public String getName() {
		return "Inventor";
	}

	@Override
	public String getDescription() {
		return """
At the end of the game, Inventors provide a number of Prestige Points equal to the number of Inventors in your tribe multiplied by the number of different Invention icons you have.

There are 10 different Invention icons.
				""";
	}
}
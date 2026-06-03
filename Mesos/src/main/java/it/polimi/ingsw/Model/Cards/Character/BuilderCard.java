package it.polimi.ingsw.Model.Cards.Character;

import java.util.List;
import java.util.Random;

import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;
import it.polimi.ingsw.View.GUI.GUICommons;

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
		return "BUILDER, discount: "+discount+", PP: "+prestigePoint+".";
	}

    @Override
    public void accept(CharacterCardVisitor visitor) {
        visitor.visit(this);
    }

	@Override
	public List<String> getTexturePaths() {
		int variant = new Random(getId().hashCode()).nextInt(2) + 1;

		return List.of(
			GUICommons.url("proprietary/cards_fronts/builder_%d.png", variant),
			GUICommons.url("proprietary/cards_fronts/card_wrapper_bls_trl.png"),
			GUICommons.url("proprietary/cards_details/builder_icons_%d_%d.png", -discount, prestigePoint)
		);
	}

	@Override
	public String getName() {
		return "Builder";
	}

	@Override
	public String getDescription() {
		return """
During the game, each Builder reduces the Food cost of every Building card you take by the amount indicated in top right corner.

At the end of the game, each Builder provides the Prestige Points indicated in the lower left corner of the card.
				""";
	}
}
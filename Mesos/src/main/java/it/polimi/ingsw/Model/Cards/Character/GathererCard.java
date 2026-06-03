package it.polimi.ingsw.Model.Cards.Character;

import java.util.List;
import java.util.Random;

import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;
import it.polimi.ingsw.View.GUI.GUICommons;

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
		return "GATHERER.";
	}

    @Override
    public void accept(CharacterCardVisitor visitor) {
        visitor.visit(this);
    }

	@Override
	public List<String> getTexturePaths() {
		int variant = new Random(getId().hashCode()).nextInt(2) + 1;

		return List.of(
			GUICommons.url("proprietary/cards_fronts/gatherer_%d.png", variant),
			GUICommons.url("proprietary/cards_fronts/card_wrapper_bll_trs.png"),
			GUICommons.url("proprietary/cards_details/gatherer_icons.png")
		);
	}

	@Override
	public String getName() {
		return "Gatherer";
	}

	@Override
	public String getDescription() {
		return """
During the Sustenance Event (see __Event tutorial__), they provide a discount of 3 Food tokens on the total you would have to pay.

**Note: You do not take any Food from the Gatherers under any circumstances.**
""";
	}

}
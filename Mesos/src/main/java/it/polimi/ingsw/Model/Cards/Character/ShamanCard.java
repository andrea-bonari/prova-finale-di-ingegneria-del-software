package it.polimi.ingsw.Model.Cards.Character;

import java.util.List;
import java.util.Random;

import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;
import it.polimi.ingsw.View.GUI.GUICommons;

/**
 * Class defining the shaman character card
 */
public class ShamanCard extends CharacterCard
{
	private final int ritualIcons;

	/**
	 * Class constructor
	 * @param era Card's era
	 * @param id Card's id
	 * @param playersNumber the minimum number of players this card can be played with
	 * @param ritualIcons the number of ritual icons of the shaman card
	 */
	public ShamanCard(int era, String id, int playersNumber, int ritualIcons)
	{
		super(era, id, playersNumber);
		this.ritualIcons=ritualIcons;
	}

	public int getRitualIcons() {return ritualIcons;}

	@Override
	public String toString()
	{
		return "SHAMAN, ritual icons: "+ritualIcons+".";
	}

    @Override
    public void accept(CharacterCardVisitor visitor) {
        visitor.visit(this);
    }

	@Override
	public List<String> getTexturePaths() {
		int variant = new Random(getId().hashCode()).nextInt(2) + 1;

		return List.of(
			GUICommons.url("proprietary/cards_fronts/shaman_%d.png", variant),
			GUICommons.url("proprietary/cards_fronts/card_wrapper_bls_trl.png"),
			GUICommons.url("proprietary/cards_details/shaman_icons_%d.png", ritualIcons)
		);
	}

	@Override
	public String getName() {
		return "Shaman";
	}

	@Override
	public String getDescription() {
		return """
Shamans can show from 1 to 3 star icons.

During the Shamanic Ritual Event, having the majority of these icons provides Prestige Points; having the minority, on the other hand, results in losing Prestige Points (see __Event tutorial__ for more details).
				""";
	}
}
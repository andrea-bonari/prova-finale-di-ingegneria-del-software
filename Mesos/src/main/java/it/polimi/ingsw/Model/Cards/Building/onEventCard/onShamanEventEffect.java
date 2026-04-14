package it.polimi.ingsw.Model.Cards.Building.onEventCard;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Enums.EventType;
import it.polimi.ingsw.Enums.ShamanEventEffectType;
import it.polimi.ingsw.Model.Player;

public class onShamanEventEffect implements BuildingEffect
{
	private final ShamanEventEffectType type;

	public onShamanEventEffect(ShamanEventEffectType type)
	{
		this.type=type;
	}

	@Override
	public void onEvent(EventType event, Player player)
	{
		if(event!=EventType.SHAMAN_RITUAL)
			return;

		switch(type)
		{
			case NO_PENALTY -> player.setShamanPenaltyImmune(true);
			case EXTRA_ICONS -> player.setBonusShamanIcons(3);
			case DOUBLE_REWARD -> player.setShamanDoublePP(true);
		}
	}

	@Override
	public String toString()
	{
		return switch(type)
		{
			case NO_PENALTY -> "During the Shamanic Ritual Event, you don't lose PP if you have fewer icons than all other players";
			case EXTRA_ICONS -> "During the Shamanic Ritual Event, your tribe has 3 additional icons";
			case DOUBLE_REWARD -> "During the Shamanic Ritual Event, if you have more icons than any of the other players, you gain double the indicated PP. You still gain PP in case of a tie.";
		};
	}
}
package it.polimi.ingsw.Model.Cards.Building.OnEventCard;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Event.ShamanRitualEventCard;
import it.polimi.ingsw.Model.Player;

public class onShamanEventThreeStarsEffect implements BuildingEffect
{
	@Override
	public void onEvent(ShamanRitualEventCard card, Player player)
	{
		player.setBonusShamanIcons(3);
    }

	@Override
	public String toString()
	{
        return "During the Shamanic Ritual Event, your tribe has 3 additional star icons.";
	}
}
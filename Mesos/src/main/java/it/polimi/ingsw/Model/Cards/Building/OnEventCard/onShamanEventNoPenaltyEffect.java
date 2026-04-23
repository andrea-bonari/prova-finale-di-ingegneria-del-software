package it.polimi.ingsw.Model.Cards.Building.OnEventCard;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Event.ShamanRitualEventCard;
import it.polimi.ingsw.Model.Player;

public class onShamanEventNoPenaltyEffect implements BuildingEffect
{
	@Override
	public void onEvent(ShamanRitualEventCard card, Player player)
	{
		player.setShamanPenaltyImmune(true);
	}

	@Override
	public String toString()
	{
		return "During the Shamanic Ritual Event, you don't lose PP if you have fewer icons than all other players.";
	}
}
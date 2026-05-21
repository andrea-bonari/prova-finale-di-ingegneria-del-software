package it.polimi.ingsw.Model.Cards.Building.OnEventCard;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Event.SustenanceEventCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterTypeCollector;
import it.polimi.ingsw.Model.Player;

// TODO FIX THIS STUFF
public class onSustenanceEventEffect implements BuildingEffect
{
	private final CharacterTypeCollector type;

	public onSustenanceEventEffect(CharacterTypeCollector type)
	{
		this.type=type;
	}

	@Override
	public void onEvent(SustenanceEventCard card, Player player)
	{
		player.setSustenanceDiscount(player.getTribe().countCharacterType(type));
	}

	@Override
	public String toString()
	{
		return "During the Sustenance Event, you have a discount of 1 food on the total you would have to pay, for each "+type+" in your tribe.";
	}
}
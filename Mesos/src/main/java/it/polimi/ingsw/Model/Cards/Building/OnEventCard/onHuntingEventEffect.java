package it.polimi.ingsw.Model.Cards.Building.OnEventCard;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Enums.CharacterType;
import it.polimi.ingsw.Enums.EventType;
import it.polimi.ingsw.Model.Player;

public class onHuntingEventEffect implements BuildingEffect
{
	@Override
	public void onEvent(EventType event, Player player)
	{
		if(event!=EventType.HUNT)
			return;

		int amount=player.getTribe().countCharacterType(CharacterType.HUNTER);
		player.addFood(amount);
		player.addPrestige(amount);
	}

	@Override
	public String toString()
	{
		return "During the Hunt Event, you take 1 food and 1 PP for each Hunter in your tribe";
	}
}
package it.polimi.ingsw.Model.Cards.Building.OnEventCard;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Event.HuntEventCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.HunterCollector;
import it.polimi.ingsw.Model.Player;

public class onHuntingEventEffect implements BuildingEffect
{
	@Override
	public void onEvent(HuntEventCard card, Player player)
	{
		int amount=player.countCharacter(new HunterCollector());
		player.addFood(amount);
		player.addPrestige(amount);
	}

	@Override
	public String toString()
	{
		return "During the Hunt Event, you take 1 food and 1 PP for each Hunter in your tribe.";
	}
}
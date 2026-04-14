package it.polimi.ingsw.Model.Cards.Building.OnEventCard;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Enums.CharacterType;
import it.polimi.ingsw.Enums.EventType;
import it.polimi.ingsw.Model.Player;

public class onPaintingEventEffect implements BuildingEffect
{
	@Override
	public void onEvent(EventType event, Player player)
	{
		if(event==EventType.CAVE_PAINTING)
			player.addFood(player.getTribe().countCharacterType(CharacterType.ARTIST));
	}

	@Override
	public String toString()
	{
		return "During the Cave Paintings Event, you take 1 food for each Artist in your tribe.";
	}
}
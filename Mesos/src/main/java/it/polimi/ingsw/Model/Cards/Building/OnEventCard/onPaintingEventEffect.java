package it.polimi.ingsw.Model.Cards.Building.OnEventCard;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Event.CavePaintingEventCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.ArtistCollector;
import it.polimi.ingsw.Model.Player;

public class onPaintingEventEffect implements BuildingEffect
{
	@Override
	public void onEvent(CavePaintingEventCard card, Player player)
	{
		player.addFood(player.countCharacter(new ArtistCollector()));
	}

	@Override
	public String toString()
	{
		return "During the Cave Paintings Event, you take 1 Food token for each Artist in your tribe.";
	}
}
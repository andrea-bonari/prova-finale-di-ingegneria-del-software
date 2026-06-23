package it.polimi.ingsw.Model.Cards.Building.OnEventCard;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Character.ArtistCard;
import it.polimi.ingsw.Model.Cards.Event.CavePaintingEventCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.ArtistCollector;
import it.polimi.ingsw.Model.Player;

/**
 * Event handling building effect that rewards the player during the Cave Paintings Event.
 * This class grants food resources scaling dynamically based on the number of {@link ArtistCard} currently present in the player's tribe.
 */
public class onPaintingEventEffect implements BuildingEffect
{
	/**
	 * Triggered during the resolution of a Cave Paintings event.
	 * Calculates the total number of Artists in the player's tribe and awards an equivalent
	 * amount of food tokens.
	 * @param card the active {@link CavePaintingEventCard}
	 * @param player the {@link Player}
	 */
	@Override
	public void onEvent(CavePaintingEventCard card, Player player)
	{
		player.addFood(player.countCharacter(new ArtistCollector()));
	}

	/**
	 * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
	 */
	@Override
	public String toString()
	{
		return "During the Cave Paintings Event, you take 1 Food token for each Artist in your tribe.";
	}
}
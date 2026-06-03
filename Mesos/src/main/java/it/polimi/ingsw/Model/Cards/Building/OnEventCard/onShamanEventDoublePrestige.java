package it.polimi.ingsw.Model.Cards.Building.OnEventCard;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Event.ShamanRitualEventCard;
import it.polimi.ingsw.Model.Player;

public class onShamanEventDoublePrestige implements BuildingEffect
{

	@Override
    public void onEvent(ShamanRitualEventCard card, Player player)
	{
        player.setShamanDoublePP(true);
    }

	@Override
	public String toString()
	{
		return "During the Shamanic Ritual Event, if you have more star icons than any of the other players, you gain double the indicated Prestige Points. You still gain Prestige Points in case of a tie.";
	}
}
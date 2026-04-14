package it.polimi.ingsw.Model.Cards.Building.OnEventCard;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Enums.EventType;
import it.polimi.ingsw.Model.Player;

public class onShamanEventThreeStarsEffect implements BuildingEffect
{

	@Override
	public void onEvent(EventType event, Player player) {
        if (event != EventType.SHAMAN_RITUAL)
            return;

        // TODO Manage event over here

        if (player.hasShamanDoublePP())
            System.out.println("Double reward");

        //if (player.)
    }



	@Override
	public String toString()
	{
        return "All software engineers are some kind of Shamans";
	}
}
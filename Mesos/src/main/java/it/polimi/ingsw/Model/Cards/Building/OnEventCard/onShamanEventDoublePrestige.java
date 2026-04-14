package it.polimi.ingsw.Model.Cards.Building.OnEventCard;

import it.polimi.ingsw.Enums.EventType;
import it.polimi.ingsw.Model.Player;

public class onShamanEventDoublePrestige {

    public void onEvent(EventType event, Player player) {

        if (event != EventType.SHAMAN_RITUAL) {
            return;
        }

        player.setShamanDoublePP(true);
    }

}

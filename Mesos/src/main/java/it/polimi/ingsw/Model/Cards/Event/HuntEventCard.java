package it.polimi.ingsw.Model.Cards.Event;

import it.polimi.ingsw.Enums.CharacterType;
import it.polimi.ingsw.Model.Cards.EventCard;
import it.polimi.ingsw.Enums.EventType;
import it.polimi.ingsw.Model.Cards.Visitors.Character.HunterCollector;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Cards.BuildingCard;
import it.polimi.ingsw.Model.Player;

/**
 * Class defining the Hunt Event Card
 */
public class HuntEventCard extends EventCard {

    private final int prestigePerHunter;

    /**
     * Class constructor
     * @param era Era to which the card belongs
	 * @param id ID of the card
	 * @param isFinal ID {@code True}, the card is a final event
     * @param prestigePerHunter Prestige points obtained for each hunter
     */
    public HuntEventCard(int era, String id, boolean isFinal, int prestigePerHunter) {
        super(era, id, EventType.HUNT, isFinal);
        this.prestigePerHunter = prestigePerHunter;
    }

    public int getPrestigePerHunter() { return prestigePerHunter; }

    /**
     * Method to resolve the event
     * @param game Reference to the given game
     */
    @Override
    public void resolve(Game game) {
        for(Player player : game.getPlayers())
        {
            int hunters = player.countCharacter(new HunterCollector());

            player.addFood(1);
            player.addPrestige(hunters * prestigePerHunter);

            for(BuildingCard b : player.getBuildings())
                b.getEffect().onEvent(EventType.HUNT, player);
        }
    }
}

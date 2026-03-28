package it.polimi.ingsw.Model.Cards.Event;

import it.polimi.ingsw.Model.Cards.EventCard;
import it.polimi.ingsw.Model.Enums.EventType;

/**
 * Class defining the Hunt Event Card
 */
public class HuntEventCard extends EventCard {

    private final int prestigePerHunter;

    /**
     * Class constructor
     * @param era Era to which the card belongs
     * @param prestigePerHunter Prestige points obtained for each hunter
     */
    public HuntEventCard(int era, int prestigePerHunter) {
        super(era, EventType.HUNT, "Hunt");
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
            int hunters = player.getTribe().countCharacterType(CharacterType.HUNTER);

            player.addFood(1);
            player.addPrestige(hunters * prestigePerHunter);

            for(BuildingCard b : player.getBuildings())
                b.getEffect().onEvent(game, player, this.getType());
        }
    }
}

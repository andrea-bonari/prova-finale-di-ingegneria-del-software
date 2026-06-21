package it.polimi.ingsw.Model.Cards.Event;

import it.polimi.ingsw.Model.Cards.EventCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.HunterCollector;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

import java.util.List;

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
        super(era, id, isFinal);
        this.prestigePerHunter = prestigePerHunter;
    }

    public int getPrestigePerHunter() { return prestigePerHunter; }

    /**
     * Method to resolve the event
     * @param game Reference to the given game
     */
    @Override
    public void resolve(Game game) {
        for(Player p : game.getPlayers())
        {
            if (!p.connected)
                continue;

            int hunters = p.countCharacter(new HunterCollector());

            p.addFood(1);
            p.addPrestige(hunters * prestigePerHunter);

			p.getBuildings().forEach(b -> b.getEffect().onEvent(this, p));
        }
    }

	@Override
	public String toString()
	{
		return "EVENT, hunt: take 1 Food token and gain the amount of "+prestigePerHunter+" Prestige Points for each Hunter in your tribe.";
	}

    @Override
    public List<String> getTexturePaths() {
        return List.of(
            	"proprietary/cards_fronts/hunt.png",
            	String.format("proprietary/cards_details/hunt_icons_1_%d.png", prestigePerHunter)
        );
    }

    @Override
    public String getName() {
        return "Hunt";
    }

    @Override
    public String getDescription() {
        return """
				Take 1 Food token and gain the amount of Prestige Points indicated on the card for each Hunter in your tribe.
				
				In this case, you would gain %d Prestige Points for each Hunter in your tribe.
				""".formatted(prestigePerHunter);
    }
}

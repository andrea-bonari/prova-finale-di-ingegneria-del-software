package it.polimi.ingsw.Model.Cards.Event;

import it.polimi.ingsw.Model.Cards.EventCard;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Class defining the Shaman Ritual Event Card
 */
public class ShamanRitualEventCard extends EventCard {

    private final int reward;
    private final int penalty;

    /**
     * Class constructor
     * @param era Era to which the card belongs
	 * @param id ID of the card
	 * @param isFinal ID {@code True}, the card is a final event
     * @param reward Reward gained from the event
     * @param penalty Penalty inflicted from the event (if not rewarded)
     */
    public ShamanRitualEventCard(int era, String id, boolean isFinal, int reward, int penalty) {
        super(era, id, isFinal);
        this.reward = reward;
        this.penalty = penalty;
    }

    public int getReward() { return reward; }
    public int getPenalty() { return penalty; }

    /**
     * Method to resolve the event
     * @param game Reference to the given game
     */
    @Override
    public void resolve(Game game) {

        Map<Player, Integer> icons=new HashMap<>();

        for(Player p:game.getPlayers())
        {
            if (!p.connected)
                continue;

			p.getBuildings().forEach(b -> b.getEffect().onEvent(this, p));

            icons.put(p, p.getTotalShamanIcons()+p.getBonusShamanIcons());
        }

        int max=icons.values().stream().mapToInt(i -> i).max().orElse(0);
        int min=icons.values().stream().mapToInt(i -> i).min().orElse(0);

        boolean tie=icons.values().stream().filter(v -> v==max).count()>1;

        for(Player p:game.getPlayers())
        {
			if (!p.connected)
				continue;

            int value=icons.get(p);

            //double if the player have most stars icons, else nothing is added
            if(value==max)
                p.addPrestige((p.hasShamanDoublePP() && !tie)?reward*2:reward);

            if(value==min)
                p.losePrestige(p.hasShamanPenaltyImmune()?0:penalty);

			//flags reset
			p.setShamanPenaltyImmune(false);
			p.setBonusShamanIcons(0);
			p.setShamanDoublePP(false);
        }
    }

	@Override
	public String toString()
	{
		return "EVENT, shamanic ritual: the player with the most icons in their tribe gains "+reward+" Prestige Points. The player with the fewest icons in their tribe loses "+penalty+" Prestige Points. " +
				"In case of a tie, all tied players gain or lose the indicate Prestige Points.";
	}

    @Override
    public List<String> getTexturePaths() {
        return List.of(
				"proprietary/cards_fronts/shamanic_ritual.png",
            	String.format("proprietary/cards_details/shamanic_ritual_icons_%d_%d.png", reward, penalty)
        );
    }

    @Override
    public String getName() {
        return "Shamanic Ritual";
    }

    @Override
    public String getDescription() {
        return """
				The player with the most star icons in their tribe gains the Prestige Points indicated on the Event card.
				
				The player with the fewest star icons in their tribe loses the indicated Prestige Points.
				
				In case of a tie, all tied players gain or lose the indicated Prestige Points.
				
				In this case, the player(s) with the most star icons in their tribe would gain %d Prestige Points, while the player(s) with the fewest star icons in their tribe would lose %d Prestige Points.
				""".formatted(reward, penalty);
    }
}
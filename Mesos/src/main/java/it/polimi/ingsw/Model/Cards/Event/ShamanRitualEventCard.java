package it.polimi.ingsw.Model.Cards.Event;

import it.polimi.ingsw.Model.Cards.BuildingCard;
import it.polimi.ingsw.Model.Cards.EventCard;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

import java.util.HashMap;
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
            p.getBuildings().stream()
                    .map(BuildingCard::getEffect)
                    .forEach(e -> e.onEvent(this, p));

            icons.put(p, p.getTotalShamanIcons()+p.getBonusShamanIcons());
        }

        int max=icons.values().stream().mapToInt(i -> i).max().orElse(0);
        int min=icons.values().stream().mapToInt(i -> i).min().orElse(0);

        boolean tie=icons.values().stream().filter(v -> v==max).count()>1;

        for(Player player:game.getPlayers())
        {
            int value=icons.get(player);

            //double if the player have most stars icons, else nothing is added
            if(value==max)
                player.addPrestige((player.hasShamanDoublePP() && !tie)?reward*2:reward);

            if(value==min)
                player.losePrestige(player.hasShamanPenaltyImmune()?0:penalty);
        }

		for(Player p: game.getPlayers())
		{
			p.setShamanPenaltyImmune(false);
			p.setBonusShamanIcons(0);
			p.setShamanDoublePP(false);
		}
    }

	@Override
	public void accept(EventCardVisitor visitor) {
		visitor.visit(this);
	}
}
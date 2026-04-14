package it.polimi.ingsw.Model.Cards.Event;

import it.polimi.ingsw.Model.Cards.BuildingCard;
import it.polimi.ingsw.Model.Cards.EventCard;
import it.polimi.ingsw.Enums.EventType;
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
        super(era, id, EventType.SHAMAN_RITUAL, isFinal);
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
        Map<Player, Integer> icons = new HashMap<>();
        int total;

        for(Player player:game.getPlayers())
        {
            total = player.getTotalShamanIcons();

            for(BuildingCard b:player.getBuildings())

                // TODO Watch out for this
                total = b.getEffect().onShamanEvent(total);

            icons.put(player, total);
        }

        int max = icons.values().stream().mapToInt(i -> i).max().orElse(0);
        int min = icons.values().stream().mapToInt(i -> i).min().orElse(0);

        int winners=(int) icons.values()
                .stream()
                .filter(v -> v==max)
                .count();

        for(Player player : game.getPlayers()) {
            int value = icons.get(player);

            // Double if the player have most stars icons, else nothing is added
            if (value == max) {
                int gain = reward;

                for (BuildingCard b : player.getBuildings())

                    // TODO Also this
                    gain = b.getEffect().onEvent(gain, true, winners > 1);

                player.addPrestige(gain);
            }

            if (value == min) {
                int loss = reward;

                for (BuildingCard b : player.getBuildings())
                    loss = b.getEffect().onEvent(0);

                player.losePrestige(loss);
            }
        }
    }

}

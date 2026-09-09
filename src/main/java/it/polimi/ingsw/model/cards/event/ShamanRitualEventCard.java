package it.polimi.ingsw.model.cards.event;

import it.polimi.ingsw.model.cards.EventCard;
import it.polimi.ingsw.model.Game;
import it.polimi.ingsw.model.Player;

import it.polimi.ingsw.utils.AssetResolver;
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
     *
     * @param era     Era to which the card belongs
     * @param id      ID of the card
     * @param isFinal ID {@code True}, the card is a final event
     * @param reward  Reward gained from the event
     * @param penalty Penalty inflicted from the event (if not rewarded)
     */
    public ShamanRitualEventCard(int era, String id, boolean isFinal, int reward, int penalty) {
        super(era, id, isFinal);
        this.reward = reward;
        this.penalty = penalty;
    }

    /**
     * @return the reward gained from the event
     */
    public int getReward() {
        return reward;
    }

    /**
     * @return the penalty inflicted from the event (if not rewarded)
     */
    public int getPenalty() {
        return penalty;
    }

    /**
     * Method to resolve the event
     *
     * @param game Reference to the given game
     */
    @Override
    public void resolve(Game game) {

        Map<Player, Integer> icons = new HashMap<>();

        for (Player p : game.getPlayers()) {
            if (!p.connected)
                continue;

            p.getBuildings().forEach(b -> b.getEffect().onEvent(this, p));

            icons.put(p, p.getTotalShamanIcons() + p.getBonusShamanIcons());
        }

        int max = icons.values().stream().mapToInt(i -> i).max().orElse(0);
        int min = icons.values().stream().mapToInt(i -> i).min().orElse(0);

        boolean tie = icons.values().stream().filter(v -> v == max).count() > 1;

        for (Player p : game.getPlayers()) {
            if (!p.connected)
                continue;

            int value = icons.get(p);

            //double if the player have most stars icons, else nothing is added
            if (value == max)
                p.addPrestige((p.hasShamanDoublePP() && !tie) ? reward * 2 : reward);

            if (value == min)
                p.losePrestige(p.hasShamanPenaltyImmune() ? 0 : penalty);

            //flags reset
            p.setShamanPenaltyImmune(false);
            p.setBonusShamanIcons(0);
            p.setShamanDoublePP(false);
        }
    }

    /**
     * @return a string representation of the card, including its type and the associated reward and penalty for the shaman ritual event.
     */
    @Override
    public String toString() {
        return "EVENT, shamanic ritual: the player with the most icons in their tribe gains " + reward + " Prestige Points. The player with the fewest icons in their tribe loses " + penalty + " Prestige Points. " +
                "In case of a tie, all tied players gain or lose the indicate Prestige Points.";
    }

    /**
     * Provides the texture paths for the shaman ritual event card, typically used for rendering the card's visual representation in the game interface.
     *
     * @return a list of strings representing the file paths to the textures associated with this event
     */
    @Override
    public List<String> getTexturePaths() {
        List<String> fromCatalog = AssetResolver.getTextures("card.shaman_ritual");
        if (!fromCatalog.isEmpty()) {
            final String r = String.valueOf(reward);
            final String p = String.valueOf(penalty);
            return fromCatalog.stream().map(s -> s.replace("{reward}", r).replace("{penalty}", p)).toList();
        }

        return List.of(
                "proprietary/cards_fronts/shamanic_ritual.png",
                String.format("proprietary/cards_details/shamanic_ritual_icons_%d_%d.png", reward, penalty)
        );
    }

    /**
     * @return the name of the event card, which is "Shamanic Ritual" in this case.
     */
    @Override
    public String getName() {
        String n = AssetResolver.getName("card.shaman_ritual");
        return n == null ? "Shamanic Ritual" : n;
    }

    /**
     * Provides a detailed description of the shaman ritual event card's effects and interactions within the game, particularly regarding its role in awarding or penalizing prestige points based on the number of shaman icons a player has.
     *
     * @return a string containing the description of the shaman ritual event card's effects
     */
    @Override
    public String getDescription() {
        String d = AssetResolver.getDescription("card.shaman_ritual");
        return d == null ? """
            The player with the most star icons in their tribe gains the Prestige Points indicated on the Event card.
                
            The player with the fewest star icons in their tribe loses the indicated Prestige Points.
                
            In case of a tie, all tied players gain or lose the indicated Prestige Points.
                
            In this case, the player(s) with the most star icons in their tribe would gain %d Prestige Points, while the player(s) with the fewest star icons in their tribe would lose %d Prestige Points.
            """.formatted(reward, penalty) : d.formatted(reward, penalty);
    }
}
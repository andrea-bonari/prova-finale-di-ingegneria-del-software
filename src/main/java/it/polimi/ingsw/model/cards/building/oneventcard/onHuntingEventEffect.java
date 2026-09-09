package it.polimi.ingsw.model.cards.building.oneventcard;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.cards.character.HunterCard;
import it.polimi.ingsw.model.cards.event.HuntEventCard;
import it.polimi.ingsw.model.cards.visitors.character.HunterCollector;
import it.polimi.ingsw.model.Player;

/**
 * Event handling building effect that amplifies both resources and scoring during the Hunt Event.<p>
 * This class scales its rewards proportionally to the concentration of {@link HunterCard}
 * residing within the player's tribe.
 */
public class onHuntingEventEffect implements BuildingEffect {
    /**
     * Triggered during the resolution of a Hunt event. Counts the total number of Hunters
     * in the tribe and awards that exact amount in both food tokens and prestige points.
     *
     * @param card   the active {@link HuntEventCard}
     * @param player the {@link Player}
     */
    @Override
    public void onEvent(HuntEventCard card, Player player) {
        int amount = player.countCharacter(new HunterCollector());
        player.addFood(amount);
        player.addPrestige(amount);
    }

    /**
     * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
     */
    @Override
    public String toString() {
        return "During the Hunt Event, you take 1 Food token and gain 1 additional Prestige Point for each Hunter in your tribe.";
    }

    @Override
    public String getName() {
        String key = "effect." + getClass().getSimpleName();
        String n = AssetResolver.getName(key);
        return n == null ? getClass().getSimpleName() : n;
    }

    @Override
    public String getDescription() {
        String key = "effect." + getClass().getSimpleName();
        String d = AssetResolver.getDescription(key);
        return d == null ? toString() : d;
    }
}
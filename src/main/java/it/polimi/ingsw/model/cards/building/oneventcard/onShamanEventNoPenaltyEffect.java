package it.polimi.ingsw.model.cards.building.oneventcard;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.cards.event.ShamanRitualEventCard;
import it.polimi.ingsw.model.Player;

/**
 * Event handling building effect that protects the player from penalty conditions during
 * the Shamanic Ritual Event.<p>
 * This class functions as a mitigation strategy, shielding the player from prestige point loss
 * if they possess the fewest star icons.
 */
public class onShamanEventNoPenaltyEffect implements BuildingEffect {
    /**
     * Triggered during the resolution of a Shamanic Ritual event.
     * Flags the player as immune to the penalty normally inflicted for coming last
     * in the star icon comparison.
     *
     * @param card   the active {@link ShamanRitualEventCard}
     * @param player the {@link Player}
     */
    @Override
    public void onEvent(ShamanRitualEventCard card, Player player) {
        player.setShamanPenaltyImmune(true);
    }

    /**
     * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
     */
    @Override
    public String toString() {
        return "During the Shamanic Ritual Event, you do not lose Prestige Points if you have fewer star icons than all other players.";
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
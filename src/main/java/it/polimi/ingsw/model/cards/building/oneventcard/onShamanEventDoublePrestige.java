package it.polimi.ingsw.model.cards.building.oneventcard;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.cards.event.ShamanRitualEventCard;
import it.polimi.ingsw.model.Player;

/**
 * Event handling building effect that enables a major scoring multiplier flag during the
 * Shamanic Ritual Event.<p>
 * This class flags the player state to allow doubling their prestige point payout if they
 * meet or tie the majority condition for star icons.
 */
public class onShamanEventDoublePrestige implements BuildingEffect {
    /**
     * Triggered during the resolution of a Shamanic Ritual event.
     * Sets the player's double prestige flag to true, indicating that any prestige points
     * won by having the most (or tied for the most) star icons will be doubled.
     *
     * @param card   the active {@link ShamanRitualEventCard}
     * @param player the {@link Player}
     */
    @Override
    public void onEvent(ShamanRitualEventCard card, Player player) {
        player.setShamanDoublePP(true);
    }

    /**
     * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
     */
    @Override
    public String toString() {
        return "During the Shamanic Ritual Event, if you have more star icons than any of the other players, you gain double the indicated Prestige Points. You still gain Prestige Points in case of a tie.";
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
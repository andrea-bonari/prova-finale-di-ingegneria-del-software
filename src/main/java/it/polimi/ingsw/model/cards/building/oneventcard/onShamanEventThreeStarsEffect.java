package it.polimi.ingsw.model.cards.building.oneventcard;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.cards.event.ShamanRitualEventCard;
import it.polimi.ingsw.model.Player;

/**
 * Event handling building effect that provides a temporary virtual asset bonus during
 * the Shamanic Ritual Event.<p>
 * This class grants the player an advantage in ritual comparisons by artificially inflating
 * their tribe's star icon count.
 */
public class onShamanEventThreeStarsEffect implements BuildingEffect {
    /**
     * Triggered during the resolution of a Shamanic Ritual event.
     * Injects a flat bonus of 3 virtual star icons into the player's total calculation
     * for the duration of the event.
     *
     * @param card   the active {@link ShamanRitualEventCard}
     * @param player the {@link Player}
     */
    @Override
    public void onEvent(ShamanRitualEventCard card, Player player) {
        player.setBonusShamanIcons(3);
    }

    /**
     * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
     */
    @Override
    public String toString() {
        return "During the Shamanic Ritual Event, your tribe has 3 additional star icons.";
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
package it.polimi.ingsw.model.cards.building.oneventcard;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.cards.character.ArtistCard;
import it.polimi.ingsw.model.cards.event.CavePaintingEventCard;
import it.polimi.ingsw.model.cards.visitors.character.ArtistCollector;
import it.polimi.ingsw.model.Player;

/**
 * Event handling building effect that rewards the player during the Cave Paintings Event.
 * This class grants food resources scaling dynamically based on the number of {@link ArtistCard} currently present in the player's tribe.
 */
public class onPaintingEventEffect implements BuildingEffect {
    /**
     * Triggered during the resolution of a Cave Paintings event.
     * Calculates the total number of Artists in the player's tribe and awards an equivalent
     * amount of food tokens.
     *
     * @param card   the active {@link CavePaintingEventCard}
     * @param player the {@link Player}
     */
    @Override
    public void onEvent(CavePaintingEventCard card, Player player) {
        player.addFood(player.countCharacter(new ArtistCollector()));
    }

    /**
     * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
     */
    @Override
    public String toString() {
        return "During the Cave Paintings Event, you take 1 Food token for each Artist in your tribe.";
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
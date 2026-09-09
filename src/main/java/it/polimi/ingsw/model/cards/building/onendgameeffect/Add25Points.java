package it.polimi.ingsw.model.cards.building.onendgameeffect;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.Player;

/**
 * Endgame scoring building effect that adds a flat, unconditional bonus
 * to the player's score.
 */
public class Add25Points implements BuildingEffect {
    /**
     * Awards a static bonus of 25 Prestige Points to the player.
     *
     * @param player the {@link Player} whose endgame score is being calculated
     */
    @Override
    public void onEndGame(Player player) {
        player.addPrestige(25);
    }

    /**
     * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
     */
    @Override
    public String toString() {
        return "At the end of the game, you gain 25 Prestige Points.";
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
package it.polimi.ingsw.model.cards.building.onendgameeffect;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.cards.visitors.character.CharacterTypeCollector;
import it.polimi.ingsw.model.Player;

/**
 * Endgame scoring building effect that rewards the player based on collection variety,
 * granting prestige points for complete sets of 6 distinct character types.
 */
public class SixDifferentCharacterSetPPEffect implements BuildingEffect {
    /**
     * Determines the total number of complete 6-character sets in possession
     * and awards 6 Prestige Points for each full set found.
     *
     * @param player the {@link Player} whose endgame score is being calculated
     */
    @Override
    public void onEndGame(Player player) {
        int sets = CharacterTypeCollector.ALL.stream()
                .mapToInt(c -> player.countCharacter(c.get()))
                .min()
                .orElse(0);

        player.addPrestige(sets * 6);
    }

    /**
     * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
     */
    @Override
    public String toString() {
        return "At the end of the game, you gain 6 Prestige Points for each set of 6 Character cards in your tribe.";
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
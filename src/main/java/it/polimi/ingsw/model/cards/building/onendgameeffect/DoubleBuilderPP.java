package it.polimi.ingsw.model.cards.building.onendgameeffect;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.cards.character.BuilderCard;
import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.visitors.character.BuilderCollector;
import it.polimi.ingsw.model.Player;

/**
 * Endgame scoring building effect that doubles the prestige points derived
 * from all {@link BuilderCard} residing in the player's tribe.
 */
public class DoubleBuilderPP implements BuildingEffect {
    /**
     * Aggregates all prestige points printed on Builder type cards in the player's
     * tribe and adds double that total amount to the player's overall prestige score.
     *
     * @param player the {@link Player} whose endgame score is being calculated
     */
    @Override
    public void onEndGame(Player player) {
        int builderPoints = player.getTribe().getCharacterType(new BuilderCollector()).stream()
                .mapToInt(CharacterCard::getPrestigePoint).sum();

        player.addPrestige(2 * builderPoints);
    }

    /**
     * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
     */
    @Override
    public String toString() {
        return "At the end of the game, you gain double the Prestige Points indicated on the Builder cards in your tribe.";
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
package it.polimi.ingsw.model.cards.building.onaddingcardeffect;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.visitors.character.CharacterTypeCollector;
import it.polimi.ingsw.model.Player;

/**
 * Represents a building effects that rewards the player with food tokens upon completing sets of six unique typed {@link CharacterCard}.<p>
 * Historical sets completed prior to acquiring this building do not yeld rewards.
 * Only newly completed sets after acquisition trigger the food payout.
 */
public class SixDifferentCharacterSetFoodEffect implements BuildingEffect {
    private int completedSet = 0;

    /**
     * Evaluates the current state of the player's tribe when a character is added.
     * If a new unique set of 6 character types is completed, awards 5 food tokens per new set.
     *
     * @param player the {@link Player} gaining the character card
     * @param card   the {@link CharacterCard} being added
     */
    @Override
    public void onCharacterAdded(Player player, CharacterCard card) {
        int setsNow = CharacterTypeCollector.ALL.stream()
                .mapToInt(c -> player.countCharacter(c.get()))
                .min()
                .orElse(0);

        if (setsNow > completedSet) {
            player.addFood(5 * (setsNow - completedSet));
            completedSet = setsNow;
        }
    }

    /**
     * Established the baseline of completed character sets at the moment of building purchase.
     * Prevents retroactive food collection for existing sets.
     *
     * @param player the {@link Player} who acquired the building
     */
    @Override
    public void onAcquire(Player player) {
        completedSet = CharacterTypeCollector.ALL.stream()
                .mapToInt(c -> player.countCharacter(c.get()))
                .min()
                .orElse(0);
    }

    /**
     * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
     */
    @Override
    public String toString() {
        return "Starting from when you have this Building, every time you complete a set of 6 different Character cards, you take 5 Food tokens. You do not receive Food tokens for sets already completed at the time of acquiring the Building.";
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
package it.polimi.ingsw.model.cards.building.onaddingcardeffect;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.cards.character.InventorCard;
import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.visitors.character.InventorCollector;
import it.polimi.ingsw.model.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a building effect that awards food tokens when matching pairs of {@link InventorCard}
 * possessing the same matching Invention Icon type are achieved.<p>
 * Pairs completed prior to the acquisition of this building are ignored for food generation.
 */
public class FoodPerInventorPair implements BuildingEffect {
    private final Map<InventorCard.InventorIconType, Integer> iconsPair = new HashMap<>();

    /**
     * Triggered when a character card is added. Verifies if the card is an Inventor,
     * and grants 3 food tokens if its addition successfully forms a new identical icon pair.
     *
     * @param player the {@link Player} gaining the character card
     * @param card   the {@link CharacterCard} being added
     */
    @Override
    public void onCharacterAdded(Player player, CharacterCard card) {
        InventorCollector check = new InventorCollector();
        card.accept(check);
        if (check.getCollected().isEmpty()) return;

        InventorCard.InventorIconType icon = card.getInventionIcon();

        int pairNow = countPairsForIcons(player, icon);
        int pairBefore = iconsPair.getOrDefault(icon, 0);

        if (pairNow > pairBefore) {
            player.addFood(3 * (pairNow - pairBefore));
            iconsPair.put(icon, pairNow);
        }
    }

    /**
     * Sets up the baseline pairs for each icon type upon acquiring the building.
     * Ensures pre-existing pairs do not mistakenly trigger bonuses.
     *
     * @param player the {@link Player} who acquired the building
     */
    @Override
    public void onAcquire(Player player) {
        for (InventorCard.InventorIconType type : InventorCard.InventorIconType.values())
            iconsPair.put(type, countPairsForIcons(player, type));
    }

    /**
     * Helper method to calculate the total current integer pairs for a specific invention icon
     * within the player's full card tribe.
     *
     * @param player the player whose tribe is evaluated
     * @param icon   the icon type to filter and pair up
     * @return total complete pairs of the specified icon type
     */
    private int countPairsForIcons(Player player, InventorCard.InventorIconType icon) {
        InventorCollector collector = new InventorCollector();
        player.getTribe().getCharacters().forEach(c -> c.accept(collector));

        return (int) collector.getCollected().stream().filter(c -> c.getInventionIcon() == icon).count() / 2;
    }

    /**
     * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
     */
    @Override
    public String toString() {
        return "Starting from when you have this Building, every time you obtain a pair of identical Inventors (with the same Invention icon), you take 3 Food tokens. You do not take Food for pairs already owned at the time of acquiring the Building.";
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
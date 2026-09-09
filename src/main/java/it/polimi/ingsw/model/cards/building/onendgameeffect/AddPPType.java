package it.polimi.ingsw.model.cards.building.onendgameeffect;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.cards.visitors.character.CharacterTypeCollector;
import it.polimi.ingsw.model.Player;

import java.util.List;

/**
 * Parametric endgame scoring building effect that add prestige points based on
 * the concentration of a specific character type category.
 */
public class AddPPType implements BuildingEffect {
    private final int prestigePoint;
    private final CharacterTypeCollector type;

    /**
     * Constructs an instance specifying the points to add and targeted character category.
     *
     * @param prestigePoint points gained per matched character
     * @param collector     the strategy collector determining the targeted type matching criteria
     */
    public AddPPType(int prestigePoint, CharacterTypeCollector collector) {
        this.prestigePoint = prestigePoint;
        this.type = collector;
    }

    /**
     * Calculates and grants prestige points directly proportional to the total population count
     * of the specified character type category inside the tribe.
     *
     * @param player the {@link Player} whose endgame score is being calculated
     */
    @Override
    public void onEndGame(Player player) {
        player.addPrestige(prestigePoint * player.countCharacter(type));
    }

    @Override
    public String toString() {
        return "At the end of the game, you gain %d Prestige Points for each %s in your tribe.".formatted(prestigePoint, type.toString());
    }

    /**
     * Provides the texture paths for the building card, dynamically generated based on the class name and character type.
     */
    @Override
    public List<String> getTexturePaths() {
        return List.of(
                String.format(
                        "proprietary/cards_details/building_%s_%s.png",
                        getClass().getSimpleName().toLowerCase(),
                        type.toString().toLowerCase()
                )
        );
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
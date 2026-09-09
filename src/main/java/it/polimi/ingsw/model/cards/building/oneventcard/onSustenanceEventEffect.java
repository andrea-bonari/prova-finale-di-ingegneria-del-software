package it.polimi.ingsw.model.cards.building.oneventcard;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.model.cards.event.SustenanceEventCard;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.cards.visitors.character.CharacterTypeCollector;
import it.polimi.ingsw.model.Player;

import java.util.List;

/**
 * Event handling building effect that applies a cost reduction logic during the Sustenance Event.<p>
 * The food cost discount scales dynamically according to the quantity of a specific type
 * of character held in the player's tribe.
 */
public class onSustenanceEventEffect implements BuildingEffect {
    private final CharacterTypeCollector type;

    public onSustenanceEventEffect(CharacterTypeCollector type) {
        this.type = type;
    }

    /**
     * Triggered during the resolution of a Sustenance event.
     * Sets a food cost discount equal to the total count of the targeted character type
     * currently owned by the player's tribe.
     *
     * @param card   the active {@link SustenanceEventCard}
     * @param player the {@link Player}
     */
    @Override
    public void onEvent(SustenanceEventCard card, Player player) {
        player.setSustenanceDiscount(player.getTribe().countCharacterType(type));
    }

    /**
     * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
     */
    @Override
    public String toString() {
        return "During the Sustenance Event, you have a discount of 1 Food token on the total you would have to pay, for each %s in your tribe.".formatted(type.toString());
    }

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
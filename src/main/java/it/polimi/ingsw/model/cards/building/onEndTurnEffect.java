package it.polimi.ingsw.model.cards.building;

import it.polimi.ingsw.model.cards.TurnOrderCard;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.model.Player;

/**
 * Represents a turn-boundary phase building effect that add food bonus whe the player move his totem back
 * to the {@link TurnOrderCard}. Not applied if the player move his totem on the last slot.
 */
public class onEndTurnEffect implements BuildingEffect {
    private final int amount;

    public onEndTurnEffect(int amount) {
        this.amount = amount;
    }

    /**
     * Evaluation step triggered at the end of a turn. Grants the extra food amount
     * only if the conditional food bonus flag parameters are flagged active.
     *
     * @param player       the {@link Player} concluding his turn
     * @param hasFoodBonus {@code true} if the player meets the requirements for food bonus
     */
    @Override
    public void onEndTurn(Player player, boolean hasFoodBonus) {
        if (hasFoodBonus) player.addFood(amount);
    }

    /**
     * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
     */
    @Override
    public String toString() {
        return "If at the end of your turn (also during the last round), when you move your Totem back to the Turn Order tile, you place it in a space that provides a bonus in Food, you immediately take 1 additional Food token. If you place the Totem in the last space, you pay 1 Food token normally, and the building has no effect.";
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
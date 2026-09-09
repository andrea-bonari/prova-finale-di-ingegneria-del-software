package it.polimi.ingsw.model.cards;

import it.polimi.ingsw.model.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Represent the turn order card in the game, which manage players placement on slots
 * and assign bonuses or penalties.<p>
 * Each TurnOrderCard has a fixed number of slots corresponding to the number of the players.
 * Players are placed on the first available slot. Certain slots provide a food bonus,
 * and the last slot applies a penalty to the player.
 */
public class TurnOrderCard {
    private final List<Player> slots;
    private final List<Integer> slotsWithBonus;

    /**
     * Constructs a TurnOrderCard initializing it with an existing turn order.
     * Players are directly placed into the slot without triggering any bonus/malus<p>
     * The size of the list determines the number of slots (2 to 5).
     *
     * @param players a list used to initialize the slot; its size defines the number of slots
     * @throws IllegalArgumentException if the number of the players is not between 2 and 5
     */
    public TurnOrderCard(List<Player> players) {
        if (players.size() < 2 || players.size() > 5)
            throw new IllegalArgumentException("Number of players must be between 2 and 5");

        slots = new ArrayList<>(players);
        slotsWithBonus = getBonusForPlayer(players.size());
    }

    /**
     * Return a list of food bonuses for the given number of slots.
     *
     * @param size the number of player slot
     * @return a list of integers representing the bonus for each slot
     * @throws IllegalStateException if the number of slots is unexpected
     */
    private List<Integer> getBonusForPlayer(int size) {
        return switch (size) {
            case 2 -> Arrays.asList(1, 0);
            case 3 -> Arrays.asList(2, 0, 0);
            case 4 -> Arrays.asList(2, 1, 0, 0);
            case 5 -> Arrays.asList(3, 1, 0, 0, 0);
            default -> throw new IllegalStateException("Unexpected value: " + size);
        };
    }

    /**
     * @return the list of slots, where each slot can be occupied by a player or be empty (null)
     */
    public List<Player> getSlots() {
        return slots;
    }

    /**
     * @return the list of bonuses for each slot
     */
    public List<Integer> getSlotsWithBonus() {
        return slotsWithBonus;
    }

    /**
     * Places a player's totem in the first available slot, applies any slot bonus,
     * and applies a penalty if the player occupies the last slot.
     *
     * @param player the player to place on the cars
     * @throws IllegalStateException if no free slot is available
     */
    public void placeTotem(Player player) {
        if (slots.contains(player))
            return;

        int freeSlot = findFirstFreeSlot();

        if (freeSlot == -1)
            throw new IllegalStateException("No free slot available");

        slots.set(freeSlot, player);

        int bonus = slotsWithBonus.get(freeSlot);
        if (bonus > 0) player.addFood(bonus);

        if (freeSlot == slots.size() - 1)
            applyLastSlotPenalty(player);
        else
            player.getBuildings().stream()
                    .map(BuildingCard::getEffect)
                    .forEach(b -> b.onEndTurn(player, bonus > 0));
    }

    /**
     * Removes a player's totem from the card
     *
     * @param player the player to remove
     */
    public void removeTotem(Player player) {
        slots.set(slots.indexOf(player), null);
    }

    /**
     * Find the first available (empty) slot in the card.
     *
     * @return the index of the first free slot, or -1 if none are available
     */
    private int findFirstFreeSlot() {
        return slots.indexOf(null);
    }

    /**
     * Applies a penalty to the player occupying the last slot:
     * spend 1 food if the players has any, otherwise loses 2 prestige points.
     *
     * @param player the player to penalize
     */
    private void applyLastSlotPenalty(Player player) {
        if (player.getFood() > 0)
            player.spendFood(1);
        else
            player.losePrestige(2);
    }

    /**
     * Return the list of {@link Player} in the order they were placed, excluding empty slots.
     *
     * @return an unmodifiable list of players in the turn order
     */
    public List<Player> getTurnOrder() {
        return slots.stream().filter(p -> p != null && p.connected).toList();
    }

    /**
     * Checks if there are any totems left to place.
     *
     * @return {@code true} if there are no more totems to place, {@code false} otherwise
     */
    public boolean isEmpty() {
        return slots.stream().allMatch(Objects::isNull);
    }
}
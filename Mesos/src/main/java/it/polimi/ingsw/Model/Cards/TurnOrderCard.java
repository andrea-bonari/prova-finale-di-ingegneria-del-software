package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Model.Cards.BuildingCard;

import java.util.*;

/**
 * Represent the turn order card in the game, which manage players placement on slots
 * and assign bonuses or penalties.<p>
 * Each TurnOrderCard has a fixed number of slots corresponding to the number of the players.
 * Players are placed on the first available slot. Certain slots provide a food bonus,
 * and the last slot applies a penalty to the player.
 */
public class TurnOrderCard
{
	private final List<Player> slots;
	private final List<Integer> slotsWithBonus;

	/**
	 * Constructs a TurnOrderCard for a given number of players.
	 * The number of players must be between 2 and 5 inclusive.
	 * @param players the number of players in the game
	 * @throws IllegalArgumentException if the number of the players is not between 2 and 5.
	 */
	public TurnOrderCard(int players)
	{
		if(players<2 || players>5)
			throw new IllegalArgumentException("Number of players must be between 2 and 5");
		
		slots=new ArrayList<>(Collections.nCopies(players, null));
		slotsWithBonus=getBonusForPlayer(players);
	}

	/**
	 * Return a list of food bonuses for the given number of slots.
	 * @param size the number of player slot
	 * @return a list of integers representing the bonus for each slot
	 * @throws IllegalStateException if the number of slots is unexpected
	 */
	private List<Integer> getBonusForPlayer(int size)
	{
		return switch(size)
		{
			case 2 -> Arrays.asList(1, 0);
			case 3 -> Arrays.asList(2, 0, 0);
			case 4 -> Arrays.asList(2, 1, 0, 0);
			case 5 -> Arrays.asList(3, 1, 0, 0, 0);
			default -> throw new IllegalStateException("Unexpected value: "+size);
		};
	}

	/**
	 * Places a player's totem in the first available slot, applies any slot bonus,
	 * and applies a penalty if the player occupies the last slot.
	 * @param player the player to place on the cars
	 * @throws IllegalStateException if no free slot is available
	 */
	public void placeTotem(Player player)
	{
		int freeSlot=findFirstFreeSlot();

		if(freeSlot==-1)
			throw new IllegalStateException("No free slot available");

		slots.set(freeSlot, player);

		int bonus=slotsWithBonus.get(freeSlot);
		if(bonus>0) player.addFood(bonus);

		if(freeSlot==slots.size()-1)
			applyLastSlotPenalty(player);
		else
			player.getBuildings().stream()
					.map(BuildingCard::getEffect)
					.forEach(b -> b.onEndTurn(player, bonus>0));
	}

	/**
	 * Removes a player's totem from the card
	 * @param player the player to remove
	 */
	public void removeTotem(Player player)
	{
		slots.set(slots.indexOf(player), null);
	}

	/**
	 * Find the first available (empty) slot in the card.
	 * @return the index of the first free slot, or -1 if none are available
	 */
	private int findFirstFreeSlot()
	{
		return slots.indexOf(null);
	}

	/**
	 * Applies a penalty to the player occupying the last slot:
	 * spend 1 food if the players has any, otherwise loses 2 prestige points.
	 * @param player the player to penalize
	 */
	private void applyLastSlotPenalty(Player player)
	{
		if(player.getFood()>0)
			player.spendFood(1);
		else
			player.losePrestige(2);
	}

	/**
	 * Return the list of {@link Player} in the order they were placed, excluding empty slots.
	 * @return an unmodifiable list of players in the turn order
	 */
	public List<Player> getTurnOrder()
	{
		return slots.stream().filter(Objects::nonNull).toList();
	}

	/**
	 * Checks if there are any totems left to place.
	 * @return {@code true} if there are no more totems to place, {@code false} otherwise
	 */
	public boolean isEmpty()
	{
		return slots.isEmpty();
	}
}
package it.polimi.ingsw.Model.Cards.Building;

import it.polimi.ingsw.Model.Player;

public class onEndTurn implements BuildingEffect
{
	private final int amount;

	public onEndTurn(int amount)
	{
		this.amount=amount;
	}

	@Override
	public void onEndTurn(Player player, boolean lastSlot, boolean hasFoodBonus)
	{
		if(!lastSlot && hasFoodBonus) player.addFood(amount);
	}

	@Override
	public String toString()
	{
		return "If at the end of your turn you place your Totem in a space that provides a bonus in food, you immediately take 1 additional food. If you place the Totem in the last space the building has no effect";
	}
}
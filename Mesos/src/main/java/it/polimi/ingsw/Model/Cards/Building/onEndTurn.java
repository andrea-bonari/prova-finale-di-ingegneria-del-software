package it.polimi.ingsw.Model.Cards.Building;

import java.util.List;

import it.polimi.ingsw.Model.Player;

public class onEndTurn implements BuildingEffect
{
	private final int amount;

	public onEndTurn(int amount)
	{
		this.amount=amount;
	}

	@Override
	public void onEndTurn(Player player, boolean hasFoodBonus)
	{
		if(hasFoodBonus) player.addFood(amount);
	}

	@Override
	public String toString()
	{
		return "If at the end of your turn (also during the last round), when you move your Totem back to the Turn Order tile, you place it in a space that provides a bonus in Food, you immediately take 1 additional Food token. If you place the Totem in the last space, you pay 1 Food token normally, and the building has no effect.";
	}
}
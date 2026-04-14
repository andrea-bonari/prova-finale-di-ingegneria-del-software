package it.polimi.ingsw.Model.Cards.Building;

import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

public class onEndRound implements BuildingEffect
{
	private final int amount;

	public onEndRound(int amount)
	{
		this.amount=amount;
	}

	@Override
	public int onEndRound()
	{
		return amount;
	}

	@Override
	public String toString()
	{
		return "After resolving all actions (once all Totems have been moved back to the Turn Order tile) and before the End of the Round phase, you can take 1 Character or 1 Building card from the top row";
	}
}
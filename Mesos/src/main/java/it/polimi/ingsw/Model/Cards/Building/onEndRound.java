package it.polimi.ingsw.Model.Cards.Building;

import it.polimi.ingsw.DTOs.OfferCardDTO;

public class onEndRound implements BuildingEffect
{
	private final OfferCardDTO action;

	public onEndRound(OfferCardDTO action)
	{
		this.action=action;
	}

	@Override
	public OfferCardDTO onEndRound()
	{
		return action;
	}

	@Override
	public String toString()
	{
		return "After resolving all actions (once all Totems have been moved back to the Turn Order tile) and before the End of the Round phase, you can take 1 Character or 1 Building card from the top row";
	}
}
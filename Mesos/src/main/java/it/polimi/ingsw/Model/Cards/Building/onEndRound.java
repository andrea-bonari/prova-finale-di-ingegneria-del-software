package it.polimi.ingsw.Model.Cards.Building;

import it.polimi.ingsw.DTOs.DTOMapper;
import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Player;

public class onEndRound implements BuildingEffect
{
	private final OfferCard action;

	public onEndRound(OfferCard action)
	{
		this.action=action;
	}

	@Override
	public void onAcquire(Player player)
	{
		action.placeTotem(player);
	}

	@Override
	public OfferCardDTO onEndRound()
	{
		return DTOMapper.toDTO(action);
	}

	@Override
	public String toString()
	{
		return "After resolving all actions (once all Totems have been moved back to the Turn Order tile) and before the End of the Round phase, you can take 1 Character or 1 Building card (paying its cost) from the top row.";
	}
}
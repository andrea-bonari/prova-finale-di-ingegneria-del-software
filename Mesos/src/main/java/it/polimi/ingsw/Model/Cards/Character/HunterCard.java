package it.polimi.ingsw.Model.Cards.Character;

import it.polimi.ingsw.enums.CharacterType;
import it.polimi.ingsw.server.gamemodel.Cards.*;
import it.polimi.ingsw.server.gamemodel.Game;
import it.polimi.ingsw.server.gamemodel.Player;

public class HunterCard extends CharacterCard
{
	private final boolean hasImmediateFoodBonus;

	public HunterCard(int era, String name, int playersNumber, boolean hasImmediateFoodBonus)
	{
		super(era, name, CharacterType.HUNTER, playersNumber);
		this.hasImmediateFoodBonus=hasImmediateFoodBonus;
	}
	
	@Override
	public void onAddedToTribe(Game game, Player player)
	{
		if(hasImmediateFoodBonus)
		{
			int food=player.getTribe().countCharacterType(CharacterType.HUNTER);
			player.addFood(food);
		}
	}

	@Override
	public String toString()
	{
		return super.toString()+(hasImmediateFoodBonus?", has immediate food.":".");
	}
}
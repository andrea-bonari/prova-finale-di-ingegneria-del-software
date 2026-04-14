package it.polimi.ingsw.Model.Cards.Building.onAddingCardEffect;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Enums.CharacterType;
import it.polimi.ingsw.Model.Player;

import java.util.HashMap;
import java.util.Map;

public class SixDifferentCharacterSetFoodEffect implements BuildingEffect
{
	private final Map<CharacterType, Integer> completedSets = new HashMap<>();

	@Override
	public void onCharacterAdded(Player player, CharacterCard card)
	{
		CharacterType type=card.getType();
		int setsNow=player.countCharacter(type)/6;
		int setsBefore=completedSets.getOrDefault(type, 0);

		if(setsNow>setsBefore)
		{
			player.addFood(5*(setsNow-setsBefore));
			completedSets.put(type, setsNow);
		}
	}

	@Override
	public void onAcquire(Player player)
	{
		for(CharacterType type:CharacterType.values())
			completedSets.put(type, player.countCharacter(type)/6);
	}

	@Override
	public String toString()
	{
		return "Every time you complete a set of 6 different character cards, you take 5 food. Not applied on the sets you already own";
	}
}
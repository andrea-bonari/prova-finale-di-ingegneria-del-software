package it.polimi.ingsw.Model.Cards.Building.OnAddingCardEffect;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Enums.CharacterType;
import it.polimi.ingsw.Model.Cards.Visitors.Character.*;
import it.polimi.ingsw.Model.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SixDifferentCharacterSetFoodEffect implements BuildingEffect
{
	private final int[] completedSet=new int[CharacterTypeCollector.ALL.size()];

	@Override
	public void onCharacterAdded(Player player, CharacterCard card)
	{
		for(int i=0; i<CharacterTypeCollector.ALL.size(); i++)
		{
			int setsNow=player.countCharacter(CharacterTypeCollector.ALL.get(i).get())/6;

			if(setsNow>completedSet[i])
			{
				player.addFood(5*(setsNow-completedSet[i]));
				completedSet[i]=setsNow;
			}
		}
	}

	@Override
	public void onAcquire(Player player)
	{
		for(int i=0; i<CharacterTypeCollector.ALL.size(); i++)
			completedSet[i]=player.countCharacter(CharacterTypeCollector.ALL.get(i).get())/6;
	}

	@Override
	public String toString()
	{
		return "Every time you complete a set of 6 different character cards, you take 5 food. Not applied on the sets you already own";
	}
}
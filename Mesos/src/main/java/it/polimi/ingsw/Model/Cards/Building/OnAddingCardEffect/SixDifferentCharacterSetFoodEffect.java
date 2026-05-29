package it.polimi.ingsw.Model.Cards.Building.OnAddingCardEffect;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterTypeCollector;
import it.polimi.ingsw.Model.Player;

public class SixDifferentCharacterSetFoodEffect implements BuildingEffect
{
	private int completedSet=0;

	@Override
	public void onCharacterAdded(Player player, CharacterCard card)
	{
		int setsNow=CharacterTypeCollector.ALL.stream()
				.mapToInt(c -> player.countCharacter(c.get()))
				.min()
				.orElse(0);

		if(setsNow>completedSet)
		{
			player.addFood(5*(setsNow-completedSet));
			completedSet=setsNow;
		}
	}

	@Override
	public void onAcquire(Player player)
	{
		completedSet=CharacterTypeCollector.ALL.stream()
				.mapToInt(c -> player.countCharacter(c.get()))
				.min()
				.orElse(0);
	}

	@Override
	public String toString()
	{
		return "Every time you complete a set of 6 different character cards, you take 5 food. Not applied on the sets you already own.";
	}
}
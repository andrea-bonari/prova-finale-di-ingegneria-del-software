package it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterTypeCollector;
import it.polimi.ingsw.Model.Player;

public class SixDifferentCharacterSetPPEffect implements BuildingEffect
{
	@Override
	public void onEndGame(Player player)
	{
		int sets=CharacterTypeCollector.ALL.stream()
				.mapToInt(c -> player.countCharacter(c.get()))
				.min()
				.orElse(0);

		player.addPrestige(sets*6);
	}

	@Override
	public String toString()
	{
		return "At the end of the game, you gain 6 Prestige Points for each set of 6 Character cards in your tribe.";
	}
}
package it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Enums.CharacterType;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterTypeCollector;
import it.polimi.ingsw.Model.Player;

public class SixDifferentCharacterSetPPEffect implements BuildingEffect
{
	@Override
	public void onEndGame(Player player)
	{
		int sets=0;

		for(int i=0; i<CharacterTypeCollector.ALL.size(); i++)
			sets+=(player.countCharacter(CharacterTypeCollector.ALL.get(i).get())/6);

		player.addPrestige(sets*6);
	}

	@Override
	public String toString()
	{
		return "At the end of the game, you gain 6 PP for each set of 6 character cards in your tribe";
	}
}
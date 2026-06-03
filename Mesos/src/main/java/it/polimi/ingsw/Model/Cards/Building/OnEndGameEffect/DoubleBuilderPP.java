package it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.BuilderCollector;
import it.polimi.ingsw.Model.Player;

public class DoubleBuilderPP implements BuildingEffect
{
	@Override
	public void onEndGame(Player player)
	{
		int builderPoints=player.getTribe().getCharacterType(new BuilderCollector()).stream()
						.mapToInt(CharacterCard::getPrestigePoint).sum();

		player.addPrestige(2*builderPoints);
	}

	@Override
	public String toString()
	{
		return "At the end of the game, you gain double the Prestige Points indicated on the Builder cards in your tribe.";
	}
}
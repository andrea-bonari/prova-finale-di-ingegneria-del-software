package it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Player;

public class Add25Points implements BuildingEffect
{
	@Override
	public void onEndGame(Player player)
	{
		player.addPrestige(25);
	}

	@Override
	public String toString()
	{
		return "At the end of the game, you gain 25 Prestige Points.";
	}
}
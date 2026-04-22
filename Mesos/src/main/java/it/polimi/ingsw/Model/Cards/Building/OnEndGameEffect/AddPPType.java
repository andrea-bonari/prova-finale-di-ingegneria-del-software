package it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Enums.CharacterType;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterTypeCollector;
import it.polimi.ingsw.Model.Player;

public class AddPPType implements BuildingEffect
{
	private final int prestigePoint;
	private final CharacterTypeCollector type;

	public AddPPType(int prestigePoint, CharacterTypeCollector collector)
	{
		this.prestigePoint=prestigePoint;
		this.type=collector;
	}

	@Override
	public void onEndGame(Player player)
	{
		player.addPrestige(prestigePoint*player.countCharacter(type));
	}

	@Override
	public String toString()
	{
		return "At the end of the game, you gain "+prestigePoint+" PP for each "+type+" in your tribe";
	}
}
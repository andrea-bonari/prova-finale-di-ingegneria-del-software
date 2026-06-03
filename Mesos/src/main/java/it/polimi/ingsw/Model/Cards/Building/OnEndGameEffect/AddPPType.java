package it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterTypeCollector;
import it.polimi.ingsw.View.GUI.GUICommons;

import java.util.List;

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
		return "At the end of the game, you gain %d Prestige Points for each %s in your tribe.".formatted(prestigePoint, type.toString());
	}

	@Override
	public List<String> getTexturePaths() {
		return List.of(
			GUICommons.url(
				"proprietary/cards_details/building_%s_%s.png",
				getClass().getSimpleName().toLowerCase(),
				type.toString().toLowerCase()
			)
		);
	}
}
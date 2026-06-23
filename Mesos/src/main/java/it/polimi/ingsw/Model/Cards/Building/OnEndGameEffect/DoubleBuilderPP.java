package it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Character.BuilderCard;
import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.BuilderCollector;
import it.polimi.ingsw.Model.Player;

/**
 * Endgame scoring building effect that doubles the prestige points derived
 * from all {@link BuilderCard} residing in the player's tribe.
 */
public class DoubleBuilderPP implements BuildingEffect
{
	/**
	 * Aggregates all prestige points printed on Builder type cards in the player's
	 * tribe and adds double that total amount to the player's overall prestige score.
	 * @param player the {@link Player} whose endgame score is being calculated
	 */
	@Override
	public void onEndGame(Player player)
	{
		int builderPoints=player.getTribe().getCharacterType(new BuilderCollector()).stream()
						.mapToInt(CharacterCard::getPrestigePoint).sum();

		player.addPrestige(2*builderPoints);
	}

	/**
	 * Provides a string representation of the building effect, describing its functionality in terms of game mechanics.
	 */
	@Override
	public String toString()
	{
		return "At the end of the game, you gain double the Prestige Points indicated on the Builder cards in your tribe.";
	}
}
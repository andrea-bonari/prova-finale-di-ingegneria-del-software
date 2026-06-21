package it.polimi.ingsw.Model.Cards.Character;

import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;
import it.polimi.ingsw.Model.Cards.Visitors.Character.HunterCollector;
import it.polimi.ingsw.Model.Player;

import java.util.List;
import java.util.Random;

/**
 * Class defining the Hunter character card
 */
public class HunterCard extends CharacterCard
{
	private final boolean hasImmediateFoodBonus;

	/**
	 * Class constructor
	 * @param era Card's era
	 * @param id Card's id
	 * @param playersNumber the minimum number of players this card can be played with
	 * @param hasImmediateFoodBonus {@code true} if the card has food bonus
	 */
	public HunterCard(int era, String id, int playersNumber, boolean hasImmediateFoodBonus)
	{
		super(era, id, playersNumber);
		this.hasImmediateFoodBonus=hasImmediateFoodBonus;
	}

	/**
	 * Callback triggered immediately when the player acquires the card, to apply instant food bonus.
	 * @param player the {@link Player} whose acquired the card
	 */
	@Override
	public void onAcquire(Player player)
	{
		if(hasImmediateFoodBonus)
		{
			int food=player.countCharacter(new HunterCollector());
			player.addFood(food);
		}
	}

	@Override
	public String toString()
	{
		return "HUNTER"+(hasImmediateFoodBonus?", has immediate food.":".");
	}

    @Override
    public void accept(CharacterCardVisitor visitor) {
        visitor.visit(this);
    }

	@Override
	public List<String> getTexturePaths() {
		int variant = new Random(getId().hashCode()).nextInt(2) + 1;

		if(hasImmediateFoodBonus) {
			return List.of(
				String.format("proprietary/cards_fronts/hunter_%d.png", variant),
					"proprietary/cards_fronts/card_wrapper_bls_trl.png",
					"proprietary/cards_details/hunter_icons_marked.png"
			);
		} else {
			return List.of(
				String.format("proprietary/cards_fronts/hunter_%d.png", variant),
					"proprietary/cards_fronts/card_wrapper_bls_trs.png",
					"proprietary/cards_details/hunter_icons.png"
			);
		}
	}

	@Override
	public String getName() {
		return "Hunter";
	}

	@Override
	public String getDescription() {
		return """
				Whenever you add a Hunter without a Food icon to your tribe, you get nothing. Whenever you add a Hunter with a food icon to your tribe, immediately take 1 Food token for each Huner in your tribe (with or without a Food icon).
				
				During the Hunt Event, you take Food and gain Prestige Points based on the number of Hunters in your tribe (see __Event tutorial__).
				""";
	}
}
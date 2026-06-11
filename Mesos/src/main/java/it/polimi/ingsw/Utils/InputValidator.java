package it.polimi.ingsw.Utils;

import it.polimi.ingsw.Exceptions.InvalidCardSelectionException;
import it.polimi.ingsw.Exceptions.NotEnoughFoodException;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.TribeCard;
import it.polimi.ingsw.Model.Player;

import java.util.List;

public class InputValidator
{
	/**
	 * Validates a sequence of card selections before applying them to the model.<p>
	 * For each selected card, the method verifies that the card exists and in not an event card.
	 * Also simulates food spending and builder discount accumulation in the order the cards
	 * are provided, without modifying any game state.
	 * The validation is atomic: if any card in the sequence is invalid, an exception is thrown and no state is changed.
	 * @param player the player performing the selection
	 * @param cardIDs the ID of the selected cards
	 * @param rows the cards currently available on the board
	 * @throws IndexOutOfBoundsException if a card ID doesn't correspond to any card in {@code rows}
	 * @throws InvalidCardSelectionException if one of the selected cards as an event card
	 * @throws NotEnoughFoodException if the player has insufficient food
	 */
	public static void validate(Player player, List<String> cardIDs, List<Card> rows)
	{
		Player local=new Player(player);
		for(String cardID:cardIDs)
		{
			Card card=rows.stream()
					.filter(c -> c.getId().equals(cardID))
					.findFirst()
					.orElseThrow(() -> new IndexOutOfBoundsException("Card not found: "+ cardID));

			if(card.isEvent())
				throw new InvalidCardSelectionException("Cannot pick event card: "+ cardID);

			local.addToTribe((TribeCard)card);
		}
	}

	public static void validate(Player player, Card card)
	{
		Player local=new Player(player);

		if(card.isEvent())
			throw new InvalidCardSelectionException("Cannot pick event card: "+ card.getId());

		local.addToTribe((TribeCard)card);
	}
}
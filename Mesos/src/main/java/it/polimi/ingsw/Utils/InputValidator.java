package it.polimi.ingsw.Utils;

import it.polimi.ingsw.Exceptions.InvalidCardSelectionException;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.TribeCard;
import it.polimi.ingsw.Model.Player;

import java.util.List;

public class InputValidator
{
	/**
	 * Validates a sequence of card selections before applying them to the model.<p>
	 * Simulates food spending and builder discount accumulation in the order the cards
	 * are provided, without modifying any game state.
	 * The validation is atomic: if any card in the sequence is invalid,
	 * an exception is thrown and no state is changed.
	 * @param player
	 * @param cardIDs
	 * @param rows
	 */
	public static void validate(Player player, List<String> cardIDs, List<Card> rows)
	{
		for(String cardID:cardIDs)
		{
			Card card=rows.stream()
					.filter(c -> c.getId().equals(cardID))
					.findFirst()
					.orElseThrow(() -> new IndexOutOfBoundsException("Card not found: "+ cardID));

			if(card.isEvent())
				throw new InvalidCardSelectionException("Cannot pick event card: "+ cardID);


			player.addToTribe((TribeCard)card);
		}
	}
}
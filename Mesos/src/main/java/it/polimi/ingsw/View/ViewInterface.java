package it.polimi.ingsw.View;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Player;

import java.util.List;
import java.util.Set;

/**
 * Represent the abstraction of the client-side view of in the MVC architecture.<p>
 * The interface define the methods that any concrete view implementation must provide to interact
 * with the user.<p>
 * It is responsible for:
 * <ul>
 *     <li>Rendering updates received from the server</li>
 *     <li>Display messages and errors</li>
 *     <li>Sending user responses back to the server</li>
 * </ul>
 */
public interface ViewInterface
{
	/**
	 * Asks the player to enter a username (blocking).<p>
	 * Called in a retry loop until the server accepts it.
	 * 
	 * @param retry {@code true} if the previous attempt was rejected (e.g., due to a duplicate username)
	 * @return the username chosen by the player
	 */
	String requirePlayerUsername(boolean retry);

	/**
	 * Update the view with a full snapshot of the current game state received from the server.
	 * @param gameDTO the data transfer object containing the complete game state
	 */
	void update(GameDTO gameDTO);

	/**
	 * Display a generic message coming from the server.
	 * @param message the message to be shown to the user
	 */
	void showMessage(String message);

	/**
	 * Display an error message to the user.
	 * @param error the error message to be shown
	 */
	void showError(String error);

	/**
	 * Display lobby information and possibly prompt user actions.
	 * @param lobby lobby snapshot
	 */
	void showLobby(LobbyDTO lobby);

	void showGame();

	void setDependencies(Player me, List<Card> cards, List<OfferCard> path);

	/**
	 * Prompts the player to choose a free path slot for their totem.
	 * Blocks until a valid slot is selected.
	 * @return the 0-index of the chosen slot int the path list
	 */
	int askPlaceTotem();

	/**
	 * Prompts the player to pick cards from the board rows.
	 * Blocks until the required number of cards has been selected.<p>
	 * EVENT cards must be excluded from the pickable options.
	 * @return set of chosen cardIDs
	 */
	Set<String> askTakeCards(int upperAmount, int lowerAmount);
}

package it.polimi.ingsw.View;

import it.polimi.ingsw.Client.ClientController;
import it.polimi.ingsw.DTOs.DatabaseDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LeaderBoardDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.client.Session;

import java.util.HashMap;
import java.util.List;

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
	 * @param session active network session
	 * @param controller client controller managing local state
	 * @param retry {@code true} if the previous attempt was rejected (e.g., due to a duplicate username)
	 */
	void askPlayerUsername(Session session, ClientController controller, boolean retry);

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
//	void showLobby(LobbyDTO lobby);

	/**
	 *
	 */
	void showLeaderBoard(LeaderBoardDTO winners);

	/**
	 * Injects the required domain model and asset dependencies into the view.
	 * @param cards the complete catalogue of cards
	 * @param path the complete setup of offer cards
	 * @param controller the reference of the clientController
	 */
	void setDependencies(HashMap<String, Card> cards, List<OfferCard> path, ClientController controller);

	void askPickCards(Session session, int[] cardsAmount);

	void askPlaceTotem(Session session);

	void askLobbySelection(Session session, LobbyStatusDTO dto);

	void askReturnToLobby(Session session);

	void updateLobbyStatus(LobbyStatusDTO.LobbyEntryDTO dto);

	void setPlayer(Player me);

    void showGlobalLeaderBoard(DatabaseDTO winners);

	void intro();
}

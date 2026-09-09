package it.polimi.ingsw.view;

import it.polimi.ingsw.client.ClientController;
import it.polimi.ingsw.dtos.DatabaseDTO;
import it.polimi.ingsw.dtos.GameDTO;
import it.polimi.ingsw.dtos.LeaderBoardDTO;
import it.polimi.ingsw.dtos.LobbyStatusDTO;
import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.model.cards.OfferCard;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Session;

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
public interface ViewInterface {
    /**
     * Asks the player to enter a username (blocking).<p>
     * Called in a retry loop until the server accepts it.
     *
     * @param session    active network session
     * @param controller client controller managing local state
     * @param retry      {@code true} if the previous attempt was rejected (e.g., due to a duplicate username)
     */
    void askPlayerUsername(Session session, ClientController controller, boolean retry);

    /**
     * Update the view with a full snapshot of the current game state received from the server.
     *
     * @param gameDTO the data transfer object containing the complete game state
     */
    void update(GameDTO gameDTO);

    /**
     * Display a generic message coming from the server.
     *
     * @param message the message to be shown to the user
     */
    void showMessage(String message);

    /**
     * Display an error message to the user.
     *
     * @param error the error message to be shown
     */
    void showError(String error);

    /**
     * Display the leaderboard at the end of the game, showing the winners and their scores.
     *
     * @param winners the data transfer object containing the leaderboard information
     */
    void showLeaderBoard(LeaderBoardDTO winners);

    /**
     * Injects the required domain model and asset dependencies into the view.
     *
     * @param cards      the complete catalogue of cards
     * @param path       the complete setup of offer cards
     * @param controller the reference of the clientController
     */
    void setDependencies(HashMap<String, Card> cards, List<OfferCard> path, ClientController controller);

    /**
     * Asks the player to pick cards from the available offer cards on the path.<p>
     * The player must select a number of cards equal to the specified {@code cardsAmount}.
     *
     * @param session     the active network session
     * @param cardsAmount the number of cards the player is required to pick
     */
    void askPickCards(Session session, int[] cardsAmount);

    /**
     * Asks the player to place a totem on an offer card on the path.
     *
     * @param session the active network session
     */
    void askPlaceTotem(Session session);

    /**
     * Asks the player to select a lobby from the list of available lobbies.
     *
     * @param session the active network session
     * @param dto     the data transfer object containing the list of available lobbies
     */
    void askLobbySelection(Session session, LobbyStatusDTO dto);

    /**
     * Asks the player to return to the lobby after a game has ended.
     *
     * @param session the active network session
     */
    void askReturnToLobby(Session session);

    /**
     * Updates the view with the current status of the lobby, including player list and game settings.
     *
     * @param dto the data transfer object containing the lobby status information
     */
    void updateLobbyStatus(LobbyStatusDTO.LobbyEntryDTO dto);

    /**
     * Sets the reference to the local player instance in the view, allowing the view to personalize the display and interactions for that player.
     *
     * @param me the local player instance
     */
    void setPlayer(Player me);

    /**
     * Displays the global leaderboard, showing the top players across all games.
     *
     * @param winners the data transfer object containing the global leaderboard information
     */
    void showGlobalLeaderBoard(DatabaseDTO winners);

    /**
     * Displays an introductory message or animation to the player when they first connect to the game.
     */
    void intro();
}

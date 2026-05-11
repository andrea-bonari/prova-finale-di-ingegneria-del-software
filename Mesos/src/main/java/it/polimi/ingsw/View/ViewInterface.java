package it.polimi.ingsw.View;

import it.polimi.ingsw.DTOs.ActionRequestDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyDTO;
import it.polimi.ingsw.Network.client.Session;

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
 *
 */
public interface ViewInterface
{
	/**
	 * Start the view, initializing any necessary resources and entering the main loop if needed.
	 */
	void start();

	/**
	 * Request the player to input a username for joining the game.<p>
	 * The view should handle the user input and return the chosen username to the controller.
	 * 
	 * @param retry indicates whether this is the first attempt to request the username or a retry after a failed attempt (e.g., due to a duplicate username)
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

	/**
	 * Handles a request sent by the server that requires user interaction
	 * @param request the action request DTO containing request details
	 */
	void request(ActionRequestDTO request);

	/**
	 * Send a response or generic object from the view to the controller, usually as a result of user action.
	 * @param response the response object to send
	 */
	void send(Object response);

	/**
	 * Set the client controller associated with the view.<p>
	 * The controller acts as the intermediary between the view and the model/server.
	 * @param controller the client controller interface to be associated
	 */
	void setController(Session controller);
}

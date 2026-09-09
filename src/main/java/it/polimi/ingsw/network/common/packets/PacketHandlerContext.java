package it.polimi.ingsw.network.common.packets;

import it.polimi.ingsw.client.ClientController;
import it.polimi.ingsw.dtos.GameDTO;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Session;
import it.polimi.ingsw.view.ViewInterface;

/**
 * Interface representing the context in which a packet is handled. It provides access to the session, view, client controller, and other relevant state information needed for processing packets.
 */
public interface PacketHandlerContext {

    /**
     * Returns the session associated with the current packet handling context. The session represents the connection between the client and server, allowing for communication and state management.
     *
     * @return the session associated with the current packet handling context
     */
    Session getSession();

    /**
     * Returns the view interface associated with the current packet handling context. The view interface is responsible for rendering the user interface and displaying game state updates to the player.
     *
     * @return the view interface associated with the current packet handling context
     */
    ViewInterface getView();

    /**
     * Returns the client controller associated with the current packet handling context. The client controller manages the client's game logic, including handling user input and coordinating interactions with the server.
     *
     * @return the client controller associated with the current packet handling context
     */
    ClientController getClientController();

    /**
     * Returns the local player associated with the current packet handling context. The local player represents the player controlled by the client, and this method provides access to their state and attributes.
     *
     * @return the local player associated with the current packet handling context
     */
    Player getLocalPlayer();

    /**
     * Sets the local player associated with the current packet handling context. This method allows for updating the local player's state and attributes based on game events or server responses.
     *
     * @param player the local player to be set in the current packet handling context
     */
    void setLocalPlayer(Player player);

    /**
     * Returns the username of the player currently pending in the packet handling context. This method provides access to the username of the player who is in the process of joining or interacting with the game.
     *
     * @return the username of the player currently pending in the packet handling context
     */
    String getPendingUsername();

    /**
     * Sets if the username phase is active in the packet handling context. This method allows for indicating whether the client is currently in the process of providing or confirming their username.
     *
     * @param active true if the username phase is active, false otherwise
     */
    void setInUsernamePhase(boolean active);

    /**
     * Returns whether the client is currently in the username phase, indicating if the client is in the process of providing or confirming their username.
     * This method allows for checking the state of the username phase in the packet handling context.
     *
     * @return
     */
    boolean isInUsernamePhase();

    /**
     * Sets whether the lobby selection phase is active in the packet handling context. This method allows for indicating whether the client is currently in the process of selecting a lobby to join.
     *
     * @param active true if the lobby selection phase is active, false otherwise
     */
    void setLobbySelectionActive(boolean active);

    /**
     * @return the pending action to be executed after the current packet handling is completed. This method provides access to any action that needs to be performed once the current packet processing is finished.
     */
    Runnable getPendingAction();

    /**
     * Sets the last game state in the packet handling context. This method allows for updating the local game state based on the received game state data transfer object (DTO).
     *
     * @param dto the game state data transfer object containing the latest game state information
     */
    void setLastGameState(GameDTO dto);

    /**
     * Updates the local player state based on the provided game state data transfer object (DTO). This method allows for synchronizing the local player's attributes and state with the latest game state information received from the server.
     *
     * @param dto the game state data transfer object containing the latest game state information
     */
    void updateLocalPlayer(GameDTO dto);

    /**
     * @return true if it is the client's turn to act in the game, false otherwise. This method allows for checking whether the client is currently expected to perform an action based on the game state and turn order.
     */
    boolean isMyTurn();

    /**
     * Executes the current turn action for the client. This method is called when it is the client's turn to act in the game, allowing for the execution of the appropriate game logic and user interactions.
     */
    void executeCurrentTurnAction();

    /**
     * Clears the pending action in the packet handling context. This method allows for resetting any action that was previously set to be executed after the current packet processing is completed, ensuring that no unintended actions are performed.
     */
    void clearPendingAction();
}

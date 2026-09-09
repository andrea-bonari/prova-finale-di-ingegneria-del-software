package it.polimi.ingsw.exceptions;

/**
 * Thrown when a player is already in the game's players list
 */
public class PlayerAlreadyInGameException extends RuntimeException {
    /**
     * Class Constructor
     *
     * @param message the message to be shown when the exception is thrown.
     */
    public PlayerAlreadyInGameException(String message) {
        super(message);
    }
}
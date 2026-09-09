package it.polimi.ingsw.exceptions;

/**
 * Thrown when a player try to perform an action when isn't his turn.
 */
public class InvalidPlayerTurnException extends RuntimeException {
    /**
     * Class Constructor
     *
     * @param message the message to be shown when the exception is thrown.
     */
    public InvalidPlayerTurnException(String message) {
        super(message);
    }
}

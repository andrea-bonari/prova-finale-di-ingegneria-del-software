package it.polimi.ingsw.exceptions;

/**
 * Thrown when the number of players is outside the allowed range.
 */
public class InvalidPlayerCountException extends RuntimeException {
    /**
     * Class Constructor
     *
     * @param message the message to be shown when the exception is thrown.
     */
    public InvalidPlayerCountException(String message) {
        super(message);
    }
}
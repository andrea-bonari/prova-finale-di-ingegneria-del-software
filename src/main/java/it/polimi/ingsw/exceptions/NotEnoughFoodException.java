package it.polimi.ingsw.exceptions;

/**
 * Thrown when a player attempt to spend more food that he had.
 */
public class NotEnoughFoodException extends RuntimeException {
    /**
     * Class Constructor
     *
     * @param message the message to be shown when the exception is thrown.
     */
    public NotEnoughFoodException(String message) {
        super(message);
    }
}

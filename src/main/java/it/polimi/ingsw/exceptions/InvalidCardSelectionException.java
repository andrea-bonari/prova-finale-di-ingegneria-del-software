package it.polimi.ingsw.exceptions;

/**
 * Thrown when a player attempt to select a card that cannot be chosen.
 * (e.g. an EventCard from the board)
 */
public class InvalidCardSelectionException extends RuntimeException {
    /**
     * Class Constructor
     *
     * @param message the message to be shown when the exception is thrown.
     */
    public InvalidCardSelectionException(String message) {
        super(message);
    }
}
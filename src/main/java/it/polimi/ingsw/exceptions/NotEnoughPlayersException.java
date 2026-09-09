package it.polimi.ingsw.exceptions;

/**
 * Thrown when attempting to start a game without any registered players.
 */
public class NotEnoughPlayersException extends RuntimeException {
    /**
     * Class Constructor
     *
     * @param message the message to be shown when the exception is thrown.
     */
    public NotEnoughPlayersException(String message) {
        super(message);
    }
}
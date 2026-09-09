package it.polimi.ingsw.exceptions;

/**
 * Thrown when a database access error occurs.
 */
public class DatabaseConnectionFailureException extends RuntimeException {
    /**
     * Class Constructor
     *
     * @param message the message to be shown when the exception is thrown.
     */
    public DatabaseConnectionFailureException(String message) {
        super(message);
    }
}

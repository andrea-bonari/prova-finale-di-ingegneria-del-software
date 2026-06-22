package it.polimi.ingsw.Exceptions;

/**
 * Thrown when a database access error occurs.
 */
public class DatabaseConnectionFailureException extends RuntimeException {
	public DatabaseConnectionFailureException(String message)
	{
		super(message);
	}
}

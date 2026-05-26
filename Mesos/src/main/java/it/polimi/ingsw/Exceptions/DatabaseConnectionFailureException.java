package it.polimi.ingsw.Exceptions;

public class DatabaseConnectionFailureException extends RuntimeException {
	public DatabaseConnectionFailureException(String message)
	{
		super(message);
	}
}

package it.polimi.ingsw.Exceptions;

/**
 * Thrown when a player try to perform an action when isn't his turn.
 */
public class InvalidPlayerTurnException extends RuntimeException {
	public InvalidPlayerTurnException(String message)
	{
		super(message);
	}
}

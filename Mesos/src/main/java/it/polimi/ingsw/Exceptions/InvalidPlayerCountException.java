package it.polimi.ingsw.Exceptions;

/**
 * Thrown when the number of players is outside the allowed range.
 */
public class InvalidPlayerCountException extends RuntimeException
{
	public InvalidPlayerCountException(String message)
	{
		super(message);
	}
}
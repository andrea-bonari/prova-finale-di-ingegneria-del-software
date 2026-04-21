package it.polimi.ingsw.Exceptions;

/**
 * Thrown when
 */
public class PlayerAlreadyInGameException extends RuntimeException
{
	public PlayerAlreadyInGameException(String message)
	{
		super(message);
	}
}
package it.polimi.ingsw.Exceptions;

/**
 * Thrown when attempting to start a game without any registered players.
 */
public class NotEnoughPlayersException extends RuntimeException
{
	public NotEnoughPlayersException(String message)
	{
		super(message);
	}
}
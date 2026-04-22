package it.polimi.ingsw.Exceptions;

/**
 * Thrown when a player is already in the game's players list
 */
public class PlayerAlreadyInGameException extends RuntimeException
{
	public PlayerAlreadyInGameException(String message)
	{
		super(message);
	}
}
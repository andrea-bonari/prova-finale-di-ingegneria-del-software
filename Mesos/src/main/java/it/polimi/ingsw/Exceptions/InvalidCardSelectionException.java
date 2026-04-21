package it.polimi.ingsw.Exceptions;

/**
 * Thrown when a player attempt to select a card that cannot be chosen.
 * (e.g. an EventCard from the board)
 */
public class InvalidCardSelectionException extends RuntimeException
{
	public InvalidCardSelectionException(String message)
	{
		super(message);
	}
}
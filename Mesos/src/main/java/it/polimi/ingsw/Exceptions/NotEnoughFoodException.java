package it.polimi.ingsw.Exceptions;

/**
 * Thrown when a player attempt to spend more food that he had.
 */
public class NotEnoughFoodException extends RuntimeException {
	public NotEnoughFoodException(String message)
	{
		super(message);
	}
}

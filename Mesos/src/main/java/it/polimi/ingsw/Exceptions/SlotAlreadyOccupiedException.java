package it.polimi.ingsw.Exceptions;

/**
 * Thrown when a player tries to place a totem on a path slot that is already occupied.
 */
public class SlotAlreadyOccupiedException extends RuntimeException
{
	public SlotAlreadyOccupiedException(String message)
	{
		super(message);
	}

	public SlotAlreadyOccupiedException(int slot)
	{
		super("Slot "+slot+" is already occupied.");
	}
}
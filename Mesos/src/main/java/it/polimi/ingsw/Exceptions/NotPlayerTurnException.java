package it.polimi.ingsw.Exceptions;

public class NotPlayerTurnException extends RuntimeException
{
	public NotPlayerTurnException(String message)
	{
		super(message);
	}
}
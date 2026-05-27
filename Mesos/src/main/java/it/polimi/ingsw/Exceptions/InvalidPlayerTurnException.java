package it.polimi.ingsw.Exceptions;

public class InvalidPlayerTurnException extends RuntimeException {
	public InvalidPlayerTurnException(String message)
	{
		super(message);
	}
}

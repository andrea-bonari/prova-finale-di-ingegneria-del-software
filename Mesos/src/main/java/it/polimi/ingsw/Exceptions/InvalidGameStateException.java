package it.polimi.ingsw.Exceptions;

import it.polimi.ingsw.Enums.GameState;

/**
 * Thrown when an operation is invoked in a game state that doesn't permit it.
 */
public class InvalidGameStateException extends RuntimeException
{
	public InvalidGameStateException(GameState expected, GameState currentState)
	{
		super("The game is in "+currentState+" mode, not in "+expected+" mode.");
	}
}
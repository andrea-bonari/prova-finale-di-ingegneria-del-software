package it.polimi.ingsw.Exceptions;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Utils.States.*;

/**
 * Thrown when an operation is invoked in a game state that doesn't permit it.
 */
public class InvalidGameStateException extends RuntimeException
{
	public InvalidGameStateException(Class<? extends State<Controller>> expected, Class<? extends State<Controller>> currentState)
	{
		super("The game is in "+currentState+" mode, not in "+expected+" mode.");
	}
}
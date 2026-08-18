package it.polimi.ingsw.Exceptions;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Utils.States.*;

/**
 * Thrown when an operation is invoked in a game state that doesn't permit it.
 */
public class InvalidGameStateException extends RuntimeException
{
	/**
	 * Class Constructor
	 * @param expected the expected state of the game.
	 * @param currentState the current state of the game.
	 */
	public InvalidGameStateException(Class<? extends State<Controller>> expected, Class<? extends State<Controller>> currentState)
	{
		super("The game is in "+currentState+", not in "+expected+".");
	}
}
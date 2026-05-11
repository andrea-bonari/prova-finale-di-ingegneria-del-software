package it.polimi.ingsw.DTOs;

import java.io.Serializable;

/**
 * Data Transfer Object representing a request sent from the server to the client,
 * asking the user to perform a specific action.
 * @param actionType the type of action requested
 * @param upperRow the amount of cards to pick from the upper row
 * @param lowerRow the amount of cards to pick from the lower row
 */
public record ActionRequestDTO(Type actionType, int upperRow, int lowerRow) implements Serializable
{
	public enum Type {
		PLACE_TOTEM, TAKE_CARD
	}

	public ActionRequestDTO(Type actionType)
	{
		this(actionType, 0, 0);
	}
} 

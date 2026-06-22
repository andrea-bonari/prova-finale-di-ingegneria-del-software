package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.View.GUI.Utils.TexturedAsset;

import java.util.List;

/**
 * Represents the abstract foundational component for all card type within the game.<p>
 * This class acts as the root of the inheritance hierarchy and implements {@link TexturedAsset} to
 * provide graphical asset for the GUI.
 */
public abstract class Card implements TexturedAsset
{
	private final int era;
	private final String id;

	/**
	 * Core constructor initializing the basic tracking attributes shared by every card.
	 * @param era the game era classification
	 * @param id the unique identifier for the card
	 */
	public Card(int era, String id)
	{
		this.era=era;
		this.id=id;
	}

    @Override
    public List<String> getTexturePaths() {
        return null;
    }

    @Override
    public String getName() {
        return null;
    }

    @Override
    public String getDescription() {
        return null;
    }

	public int getEra() {return this.era;}
	public String getId() {return this.id;}

	/**
	 * Type-checking utility to determine if this card is a building type.
	 * @return {@code true} if this card is an instance of {@link BuildingCard}, {@code false} otherwise
	 */
	public boolean isBuilding() {return false;}

	/**
	 * Type-checking utility to determine if this card is an event type.
	 * @return {@code true} if this card is an instance of {@link EventCard}, {@code false} otherwise
	 */
	public boolean isEvent() {return false;}
}
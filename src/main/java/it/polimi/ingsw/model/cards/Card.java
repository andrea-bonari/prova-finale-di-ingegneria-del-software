package it.polimi.ingsw.model.cards;

import it.polimi.ingsw.view.gui.utils.TexturedAsset;

import java.util.List;

/**
 * Represents the abstract foundational component for all card type within the game.<p>
 * This class acts as the root of the inheritance hierarchy and implements {@link TexturedAsset} to
 * provide graphical asset for the GUI.
 */
public abstract class Card implements TexturedAsset {
    private final int era;
    private final String id;

    /**
     * Core constructor initializing the basic tracking attributes shared by every card.
     *
     * @param era the game era classification
     * @param id  the unique identifier for the card
     */
    public Card(int era, String id) {
        this.era = era;
        this.id = id;
    }

    /**
     * @return the texture paths associated with this card for GUI rendering
     */
    @Override
    public List<String> getTexturePaths() {
        return null;
    }

    /**
     * @return the name of this card for GUI display
     */
    @Override
    public String getName() {
        return null;
    }

    /**
     * @return the description of this card for GUI display
     */
    @Override
    public String getDescription() {
        return null;
    }

    /**
     * @return the game era classification of this card
     */
    public int getEra() {
        return this.era;
    }

    /**
     * @return the unique identifier string of this card
     */
    public String getId() {
        return this.id;
    }

    /**
     * Type-checking utility to determine if this card is a building type.
     *
     * @return {@code true} if this card is an instance of {@link BuildingCard}, {@code false} otherwise
     */
    public boolean isBuilding() {
        return false;
    }

    /**
     * Type-checking utility to determine if this card is an event type.
     *
     * @return {@code true} if this card is an instance of {@link EventCard}, {@code false} otherwise
     */
    public boolean isEvent() {
        return false;
    }
}
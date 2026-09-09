package it.polimi.ingsw.model.cards;

import it.polimi.ingsw.model.Game;

/**
 * Abstract class defining the structural blueprints and execution behavior for game Event Cards.<p>
 * Event cards represent events that are executed through the game context.
 */
public abstract class EventCard extends Card {

    private final boolean isFinal;

    /**
     * Class constructor
     *
     * @param era     Era to which the card belongs
     * @param id      ID of the card
     * @param isFinal If {@code True}, the card is a final event
     */
    public EventCard(int era, String id, boolean isFinal) {
        super(era, id);
        this.isFinal = isFinal;
    }

    /**
     * Overrides card type validation checks to signal that this is an event card.
     *
     * @return {@code true} unconditionally
     */
    @Override
    public boolean isEvent() {
        return true;
    }

    /**
     * Checks if this card is designated as a final event card.
     *
     * @return {@code true} if it is a final event, {@code false} otherwise[
     */
    public boolean isFinal() {
        return isFinal;
    }

    /**
     * Classification check denoting whether this event is sustenance event card or not.
     *
     * @return {@code true} if it a sustenance event card, {@code false} by default
     */
    public boolean isSustenance() {
        return false;
    }

    /**
     * Abstract evaluation trigger containing the main mechanical side effects to execute
     * when this event card is processed.
     *
     * @param game the {@link Game} context state instance
     */
    public abstract void resolve(Game game);
}

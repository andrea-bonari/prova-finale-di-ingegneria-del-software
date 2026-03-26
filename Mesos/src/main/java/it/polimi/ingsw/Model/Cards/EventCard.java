package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.Model.Enums.EventType;

/**
 * Abstract class defining the EventCard
 */
public abstract class EventCard extends Card {

    private final EventType type;

    /**
     * Class constructor
     * @param era Era to which the card belongs
     * @param type Event type
     * @param name Name of the card
     */
    public EventCard(int era, EventType type, String name) {
        super(era, name);
        this.type = type;
    }

    public EventType getType() {return this.type;}

    public abstract void resolve(Game game);
}

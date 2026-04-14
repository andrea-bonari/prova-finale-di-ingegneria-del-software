package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.Enums.EventType;
import it.polimi.ingsw.Model.Game;

/**
 * Abstract class defining the EventCard
 */
public abstract class EventCard extends Card {

    private final EventType type;
	private final boolean isFinal;

    /**
     * Class constructor
     * @param era Era to which the card belongs
	 * @param id ID of the card
     * @param type Event type
	 * @param isFinal If {@code True}, the card is a final event
     */
    public EventCard(int era, String id, EventType type, boolean isFinal) {
        super(era, id);
        this.type = type;
		this.isFinal=isFinal;
    }

    public EventType getType() {return this.type;}
	public boolean isFinal() {return isFinal;}

    public abstract void resolve(Game game);

	@Override
	public boolean isEvent() {return true;}
}

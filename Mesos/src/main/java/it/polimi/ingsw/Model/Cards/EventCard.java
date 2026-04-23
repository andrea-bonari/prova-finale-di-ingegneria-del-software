package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.Model.Cards.Event.EventCardVisitor;
import it.polimi.ingsw.Model.Game;

/**
 * Abstract class defining the EventCard
 */
public abstract class EventCard extends Card {

	private final boolean isFinal;

    /**
     * Class constructor
     * @param era Era to which the card belongs
	 * @param id ID of the card
	 * @param isFinal If {@code True}, the card is a final event
     */
    public EventCard(int era, String id, boolean isFinal) {
        super(era, id);
		this.isFinal=isFinal;
    }

	public boolean isFinal() {return isFinal;}

    public abstract void resolve(Game game);

	@Override
	public boolean isEvent() {return true;}

	public boolean isSustenance() {return false;}
	public abstract void accept(EventCardVisitor visitor);
}

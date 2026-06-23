package it.polimi.ingsw.Events;

/**
 * Event that is sent when a player takes cards from the board.
 */
public class TakeCardsEvent extends Event {
    /**
     * Class Constructor.
     *
     * @param senderID ID of the sender of such event.
     */
    public TakeCardsEvent(String senderID) {
        super(senderID);
    }
}

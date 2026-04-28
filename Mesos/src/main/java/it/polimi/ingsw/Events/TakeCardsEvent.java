package it.polimi.ingsw.Events;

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

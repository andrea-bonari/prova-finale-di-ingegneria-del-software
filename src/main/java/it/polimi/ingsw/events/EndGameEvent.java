package it.polimi.ingsw.events;

/**
 * Event that is sent when the game ends.
 */
public class EndGameEvent extends Event {

    /**
     * Class Constructor.
     *
     * @param senderID ID of the sender of such event.
     */
    public EndGameEvent(String senderID) {
        super(senderID);
    }
}

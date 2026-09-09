package it.polimi.ingsw.events;

/**
 * Event that is sent when the game starts.
 */
public class StartGameEvent extends Event {
    /**
     * Class Constructor
     *
     * @param senderID ID of the sender of such event.
     */
    public StartGameEvent(String senderID) {
        super(senderID);
    }

    ;
}

package it.polimi.ingsw.Events;

/**
 * Event that is sent when the game needs to resolve the current state of the game.
 */
public class ResolveEvent extends Event {
    /**
     * Class Constructor.
     *
     * @param senderID ID of the sender of such event.
     */
    public ResolveEvent(String senderID) {
        super(senderID);
    }

}

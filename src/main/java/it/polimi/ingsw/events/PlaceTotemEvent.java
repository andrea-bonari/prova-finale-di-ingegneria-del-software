package it.polimi.ingsw.events;

/**
 * Event that is sent when a player places a totem on the board.
 */
public class PlaceTotemEvent extends Event {
    /**
     * Class Constructor.
     *
     * @param senderID ID of the sender of such event.
     */
    public PlaceTotemEvent(String senderID) {
        super(senderID);
    }
}

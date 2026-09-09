package it.polimi.ingsw.events;

import java.io.Serializable;


/**
 * Abstract Event class. Can be serialized.
 */
public abstract class Event implements Serializable {
    private final String senderID;
    // private final UUID uuid = UUID.randomUUID();

    /**
     * Class Constructor.
     *
     * @param senderID ID of the sender of such event.
     */
    public Event(String senderID) {
        this.senderID = senderID;
    }

    /**
     * Getter for the ID of the sender of such event.
     *
     * @return the ID of the sender of such event.
     */
    public String getSenderID() {
        return senderID;
    }
}

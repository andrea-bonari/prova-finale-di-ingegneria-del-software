package it.polimi.ingsw.Events;

import java.io.Serializable;


/**
 * Abstract Event class. Can be serialized.
 */
public abstract class Event implements Serializable {
    private final String senderID;
    private final long timestamp;
    // private final UUID uuid = UUID.randomUUID();

    /**
     * Class Constructor.
     * @param senderID ID of the sender of such event.
     */
    public Event(String senderID) {
        this.senderID = senderID;
        this.timestamp = System.currentTimeMillis();
    }

    public String getSenderID() {
        return senderID;
    }
}

package it.polimi.ingsw.Utils;

import java.io.Serializable;

public abstract class Event implements Serializable {
    private final String senderID;
    private final long timestamp;

    public Event(String senderID) {
        this.senderID = senderID;
        this.timestamp = System.currentTimeMillis();
    }
}

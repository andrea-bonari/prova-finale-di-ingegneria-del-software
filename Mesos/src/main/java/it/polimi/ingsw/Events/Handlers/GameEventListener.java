package it.polimi.ingsw.Events.Handlers;

import it.polimi.ingsw.Events.Event;

public class GameEventListener implements EventListener {

    public void processEvent(Event event) {
        System.out.println("Game event received: " + event + " Listener: " + this);
    }

    @Override
    public String toString() {
        return "GameEventListener";
    }
}

package it.polimi.ingsw.tmp;

import it.polimi.ingsw.Utils.Event;
import it.polimi.ingsw.Utils.EventListener;

public class GameEventListener implements EventListener {

    public void processEvent(Event event) {
        System.out.println("Game event received: " + event + " Listener: " + this);
    }

    @Override
    public String toString() {
        return "GameEventListener";
    }
}

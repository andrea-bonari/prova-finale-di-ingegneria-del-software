package it.polimi.ingsw.events.handlers;

import it.polimi.ingsw.events.Event;

/**
 * EventListener interface. Whoever implements this can subscribe to events via the
 * EventBroker.
 */
public interface EventListener {
    /**
     * Method used to process the event.
     *
     * @param event Event to be processed.
     */
    <T extends Event> void processEvent(T event);
}

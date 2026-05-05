package it.polimi.ingsw.Events.Handlers;


import it.polimi.ingsw.Events.Event;

/**
 * EventListener interface. Whoever implements this can subscribe to events via the
 * EventBroker.
 */
public interface EventListener {

    /**
     * Method used to process the event.
     * @param event Event to be processed.
     */
    <T extends Event> void processEvent(T event);

}

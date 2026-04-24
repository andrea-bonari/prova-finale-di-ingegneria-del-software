package it.polimi.ingsw.Utils;


/**
 * EventListener interface. Whoever implements this can subscribe to events via the
 * EventBroker.
 */
public interface EventListener {

    /**
     * Method used to process the event.
     * @param event Event to be processed.
     */
    void processEvent(Event event);

}

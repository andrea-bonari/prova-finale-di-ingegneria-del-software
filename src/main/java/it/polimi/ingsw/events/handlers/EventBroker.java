package it.polimi.ingsw.events.handlers;

import it.polimi.ingsw.events.Event;

/**
 * EventBroker interface.
 * This is used for managing events during the game. The EventBroker implements the pub-sub paradigm.
 * Each listener can subscribe or unsubscribe to a list of events.
 *
 * @param <T> Generic type, subclass of event listener.
 */
public interface EventBroker<T extends EventListener> {
    /**
     * Used to subscribe a listener to the given events.
     *
     * @param listener Listener to subscribe.
     * @param events   Variadic argument consisting in zero or more events that the Listener wants
     *                 to subscribe to.
     */
    void subscribe(T listener, @SuppressWarnings("unchecked") Class<? extends Event>... events);

    /**
     * Used to unsubscribe a listener to the given events.
     *
     * @param listener Listener to unsubscribe.
     * @param events   Variadic argument consisting in zero or more events that the Listener wants
     *                 to unsubscribe from.
     */
    void unsubscribe(T listener, @SuppressWarnings("unchecked") Class<? extends Event>... events);

    /**
     * Used to publish an event. Notifies all listeners subscribed.
     *
     * @param event Event to publish.
     */
    void publish(Event event);
}

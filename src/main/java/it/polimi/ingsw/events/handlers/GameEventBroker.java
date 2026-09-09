package it.polimi.ingsw.events.handlers;

import it.polimi.ingsw.events.Event;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Implementation of the EventBroker interface for handling game events. It allows listeners to subscribe to specific events and notifies them when those events are published.
 * This class uses a thread-safe data structure to manage listeners and their subscriptions.
 * It implements the pub-sub paradigm, allowing for decoupled communication between event producers and consumers
 */
public class GameEventBroker implements EventBroker<EventListener> {

    private final Map<Class<? extends Event>, List<EventListener>> listeners = new ConcurrentHashMap<>();

    /**
     * Subscribes a listener to the specified events. The listener will be notified when any of the subscribed events are published.
     *
     * @param listener the listener to subscribe
     * @param events   the events to subscribe to
     */
    @SafeVarargs
    public synchronized final void subscribe(EventListener listener, Class<? extends Event>... events) {

        for (Class<? extends Event> event : events) {
            listeners.computeIfAbsent(event, k -> new CopyOnWriteArrayList<>()).add(listener);
        }

    }

    /**
     * Unsubscribes a listener from the specified events. The listener will no longer be notified when any of the unsubscribed events are published.
     *
     * @param listener the listener to unsubscribe
     * @param events   the events to unsubscribe from
     */
    @SafeVarargs
    public synchronized final void unsubscribe(EventListener listener, Class<? extends Event>... events) {

        for (Class<? extends Event> event : events) {
            listeners.get(event).remove(listener);
        }

    }

    /**
     * Publishes an event to all subscribed listeners. Each listener that has subscribed to the event's class will have its processEvent method called with the event as an argument.
     *
     * @param event the event to publish
     */
    public synchronized void publish(Event event) {
        List<EventListener> eventListeners = listeners.get(event.getClass());
        if (eventListeners != null)
            eventListeners.forEach(listener -> listener.processEvent(event));
    }
}

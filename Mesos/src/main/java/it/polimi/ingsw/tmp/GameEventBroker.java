package it.polimi.ingsw.tmp;

import it.polimi.ingsw.Utils.Event;
import it.polimi.ingsw.Utils.EventBroker;
import it.polimi.ingsw.Utils.EventListener;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameEventBroker implements EventBroker<EventListener> {

    private final Map<Class<? extends Event>, List<EventListener>> listeners = new ConcurrentHashMap<>();

    /*
    public GameEventBroker(Class<? extends Event>... events) {

        for (Class<? extends Event> event : events) {
            listeners.put(event, new ArrayList<>());
        }
    }
    */

    @SafeVarargs
    public final void subscribe(EventListener listener, Class<? extends Event>... events) {

        for (Class<? extends Event> event : events) {
            listeners.computeIfAbsent(event, k -> new CopyOnWriteArrayList<>()).add(listener);
        }

    }

    @SafeVarargs
    public final void unsubscribe(EventListener listener, Class<? extends Event>... events) {

        for (Class<? extends Event> event : events) {
            listeners.get(event).remove(listener);
        }

    }

    public void publish(Event event) {
        List<EventListener> eventListeners = listeners.get(event.getClass());
        if (eventListeners != null)
            eventListeners.forEach(listener -> listener.processEvent(event));
    }
}

package it.polimi.ingsw.Utils;

import it.polimi.ingsw.Utils.Event;

public interface EventBroker <T extends EventListener> {

    void subscribe(T listener, Class<? extends Event>... events);
    void unsubscribe(T listener,  Class<? extends Event>... events);
    void publish(Event event);

}

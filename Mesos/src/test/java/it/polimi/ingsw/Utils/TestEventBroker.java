package it.polimi.ingsw.Utils;

import it.polimi.ingsw.Events.GameEventBroker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class TestEventBroker {

    private EventBroker<EventListener> broker;


    static class TestEvent extends Event {
        public TestEvent(String senderId) { super(senderId); }
    }

    class TestEventA extends Event {
        public TestEventA(String senderId) { super(senderId); }
    }

    class TestEventB extends Event {
        public TestEventB(String senderId) { super(senderId); }
    }


    @BeforeEach
    public void setup() {
        broker = new GameEventBroker();
    }

    @AfterEach
    public void teardown() {
        broker = null;
    }

    @Test
    void subscribedListenerReceivesPublishedEvent() {

        List<Event> received = new ArrayList<>();
        EventListener listener = event -> received.add(event);
        broker.subscribe(listener, TestEvent.class);


        broker.publish(new TestEvent("sender1"));


        assertEquals(1, received.size());
    }

    @Test
    void unsubscribedListenerDoesNotReceiveEvent() {
        List<Event> received = new ArrayList<>();
        EventListener listener = event -> received.add(event);
        broker.subscribe(listener, TestEvent.class);
        broker.unsubscribe(listener, TestEvent.class);

        broker.publish(new TestEvent("sender1"));

        assertTrue(received.isEmpty());
    }

    @Test
    void listenerReceivesOnlySubscribedEventTypes() {
        List<Event> received = new ArrayList<>();
        EventListener listener = event -> received.add(event);
        broker.subscribe(listener, TestEventA.class); // solo A

        broker.publish(new TestEventA("s1"));
        broker.publish(new TestEventB("s2")); // non deve arrivare

        assertEquals(1, received.size());
        assertInstanceOf(TestEventA.class, received.get(0));
    }


}

package it.polimi.ingsw.Events.Handlers;

import it.polimi.ingsw.Events.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static junit.framework.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class TestEventBroker {

    static class Listener implements EventListener {
        final List<Event> received = new ArrayList<>();

        @Override
        public <T extends Event> void processEvent(T event) {
            received.add(event);
        }

        int count() {
            return received.size();
        }

        Event last() {
            return received.get(received.size()-1);
        }
    }

    private GameEventBroker broker;
    private Listener listener1, listener2;

    @BeforeEach
    public void setUp() {
        broker = new GameEventBroker();
        listener1 = new Listener();
        listener2 = new Listener();
    }

    @AfterEach
    public void tearDown() {
        broker = null;
        listener1 = null;
        listener2 = null;
    }

    /**
     * Publish with no subscribers
     */
    @Test
    public void testBrokerNoSub() {
        assertDoesNotThrow(() -> broker.publish(new StartGameEvent("Ale")));
    }

    /**
     * Publish with single subscriber
     */
    @Test
    public void testBrokerSub() {
        broker.subscribe(listener1, StartGameEvent.class);
        broker.publish(new StartGameEvent("Andre"));

        assertEquals(1, listener1.count());
        assertInstanceOf(StartGameEvent.class, listener1.last());
    }

    /**
     * Publish two events with single subscriber
     */
    @Test
    void publishTwice() {
        broker.subscribe(listener1, StartGameEvent.class);
        broker.publish(new StartGameEvent("test"));
        broker.publish(new StartGameEvent("test"));

        assertEquals(2, listener1.count());
    }

    /**
     * Subscriber does not get updated if he receives a different event type
     */
    @Test
    void testDiffEventType() {
        broker.subscribe(listener1, StartGameEvent.class);
        broker.publish(new AddPlayerEvent("sender", "Testa"));

        assertEquals(0, listener1.count());
    }

    /**
     * Listener does not receive update after unsubscription
     */
    @Test
    void listenerUnsubscribe() {
        broker.subscribe(listener1, StartGameEvent.class);
        broker.publish(new StartGameEvent("test"));
        broker.unsubscribe(listener1, StartGameEvent.class);
        broker.publish(new StartGameEvent("Tom"));
        assertEquals(1, listener1.count());
        assertInstanceOf(StartGameEvent.class, listener1.last());
    }


    /**
     * Multiple listeners subscribe to the same Event and receive them
     */
    @Test
    void multipleListeners() {
        broker.subscribe(listener1, StartGameEvent.class);
        broker.publish(new StartGameEvent("test"));
        broker.subscribe(listener2, StartGameEvent.class);
        broker.publish(new StartGameEvent("test"));

        assertEquals(2, listener1.count());
        assertEquals(1, listener2.count());
    }


    /**
     * Multiple listeners subscribe to multiple Event and receive them
     */
    @Test
    void multipleListenersVarargs() {
        broker.subscribe(listener1, StartGameEvent.class, AddPlayerEvent.class, EndGameEvent.class);
        broker.publish(new StartGameEvent("test"));
        broker.publish(new EndGameEvent("test"));
        broker.subscribe(listener2, StartGameEvent.class, AddPlayerEvent.class, EndGameEvent.class);
        broker.publish(new StartGameEvent("test"));
        broker.publish(new EndGameEvent("test"));
        broker.publish(new AddPlayerEvent("sender", "Ciao"));
        broker.publish(new BuildingEffectsEvent("test"));

        assertEquals(5, listener1.count());
        assertEquals(3, listener2.count());
    }

    /**
     * Multiple listeners subscribe to different multiple Event and receive them
     */
    @Test
    void multipleListenersVarargs2() {
        broker.subscribe(listener1, StartGameEvent.class, AddPlayerEvent.class, EndGameEvent.class);
        broker.publish(new StartGameEvent("test"));
        broker.publish(new EndGameEvent("test"));
        broker.subscribe(listener2, StartGameEvent.class, BuildingEffectsEvent.class);
        broker.publish(new StartGameEvent("test"));
        broker.publish(new EndGameEvent("test"));
        broker.publish(new AddPlayerEvent("sender", "Ciao"));
        broker.publish(new BuildingEffectsEvent("test"));

        assertEquals(5, listener1.count());
        assertEquals(2, listener2.count());
    }


    /**
     * Test if senderID is correctly propagated
     */
    @Test
    void senderIDPropagation()  {
        broker.subscribe(listener1, AddPlayerEvent.class);
        broker.publish(new AddPlayerEvent("Anco", "Marzio"));

        assertEquals("Anco", listener1.last().getSenderID());
    }


    /**
     * Test if when publishing concurrently anything is dropped/exceptions are thrown
     */
    @Test
    void concurrentPublish() throws InterruptedException {
        int threads = 100;
        int eventsPerThread = 100;

        broker.subscribe(listener1, AddPlayerEvent.class);

        List<Thread> workers = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            final int id = t;
            workers.add(new Thread(() -> {
                for (int i = 0; i < eventsPerThread; i++) {
                    broker.publish(new AddPlayerEvent("T" + id, "P" + i));
                }
            }));
        }

        workers.forEach(Thread::start);
        for (Thread w : workers) w.join();

        assertEquals(threads * eventsPerThread, listener1.count());
    }

    /**
     * Concurrent calls to subscribe, unsubscribe and publish should not throw exceptions
     * @throws InterruptedException
     */
    @Test
    void concurrentSubscribeAndPublish() throws InterruptedException {
        Thread publisher = new Thread(() -> {
            for (int i = 0; i < 200; i++)
                broker.publish(new StartGameEvent("pub"));
        });
        Thread subscriber = new Thread(() -> {
            for (int i = 0; i < 50; i++)
                broker.subscribe(new Listener(), StartGameEvent.class);
        });

        assertDoesNotThrow(() -> {
            publisher.start();
            subscriber.start();
            publisher.join();
            subscriber.join();
        });
    }


}
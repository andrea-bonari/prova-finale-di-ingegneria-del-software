package it.polimi.ingsw.Utils;

import it.polimi.ingsw.Events.Event;
import it.polimi.ingsw.Utils.States.State;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


/**
 * Generic thread-safe FSM interface. This abstract class provides the interface for an easily
 * integrable Finite State Machine
 * @param <T> Generic type. It represents a subclass of the State object.
 */
public abstract class FSM <T extends State<?>> {

    private final T initialState;
    private T currentState;

    /**
     * Map of transitions. Each transition is not only mapped on the starting and landing
     * state, but also on the event triggering such transition.
     */
    private final Map<T, Map<Class<? extends Event>, Function<Event, T>>> transitions = new HashMap<>();


    /**
     * FSM Constructor
     * @param initialState Reset state of the FSM
     */
    public FSM (T initialState) {
        this.initialState = initialState;
        this.currentState = initialState;
    }

    /**
     * Add a transition to the FSM
     * @param from Initial state
     * @param factory Helper type-safe factory function to produce the new state
     */
    protected synchronized <E extends Event> void addTransition(T from, Class<E> eventType, Function<E, T> factory) {
        transitions.computeIfAbsent(from, k -> new HashMap<>()).put(eventType, e -> factory.apply(eventType.cast(e)));
    }


    /**
     * Method to handle event, to use with the eventBroker
     * @param e Event to handle
     */
    public synchronized void handleEvent(Event e) {
        Map<Class<? extends Event>, Function<Event, T>> possibleTransitions = transitions.get(currentState);
        if (possibleTransitions == null) return;

        Function<Event, T> factory = possibleTransitions.get(e.getClass());
        if (factory == null) return;

        currentState.onExit();
        currentState = factory.apply(e);
        currentState.onEntry();

    }


    /**
     * Method to transition from one state to the other
     * @param landing Landing state after transition
     */
    public synchronized void transition(T landing) {
        currentState = landing;
    }

    /**
     * Reset the FSM to its initial state (Shouldn't be needed, but I put it anyway)
     */
    public synchronized void reset() {
        currentState = initialState;
    }



    /**
     * Getter methods just for utility
     */
    public synchronized T getCurrentState() { return currentState; }
    public synchronized T getInitialState() { return initialState; }

}

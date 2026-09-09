package it.polimi.ingsw.utils;

import it.polimi.ingsw.events.Event;
import it.polimi.ingsw.utils.states.State;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


/**
 * Generic thread-safe finite state machine.
 * <p>
 * Manages the current state and a transition table keyed by source state and
 * triggering event type.
 *
 * @param <T> concrete state type handled by this FSM
 */
public abstract class FSM<T extends State<?>> {

    private final T initialState;
    private T currentState;

    /**
     * Map of transitions. Each transition is not only mapped on the starting and landing
     * state, but also on the event triggering such transition.
     */
    private final Map<T, Map<Class<? extends Event>, Function<Event, T>>> transitions = new HashMap<>();

    /**
     * Creates a new FSM initialized in the given state.
     *
     * @param initialState initial (and reset) state
     */
    public FSM(T initialState) {
        this.initialState = initialState;
        this.currentState = initialState;
    }

    /**
     * Registers a transition from a source state on a specific event type.
     *
     * @param from      source state
     * @param eventType event class that triggers this transition
     * @param factory   function building the destination state from the event
     * @param <E>       concrete event type
     */
    protected synchronized <E extends Event> void addTransition(T from, Class<E> eventType, Function<E, T> factory) {
        transitions.computeIfAbsent(from, k -> new HashMap<>()).put(eventType, e -> factory.apply(eventType.cast(e)));
    }

    /**
     * Handles an incoming event and performs a transition if one is registered.
     * <p>
     * If no transition exists for the current state and event type, the call has
     * no effect.
     *
     * @param e event to process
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
     * Forces a transition to the provided state.
     *
     * @param landing destination state
     */
    public synchronized void transition(T landing) {
        currentState = landing;
    }

    /**
     * Resets the FSM to the initial state.
     */
    public synchronized void reset() {
        currentState = initialState;
    }

    /**
     * Returns the current state.
     *
     * @return current state
     */
    public synchronized T getCurrentState() {
        return currentState;
    }

    /**
     * Returns the initial state configured at construction time.
     *
     * @return initial state
     */
    public synchronized T getInitialState() {
        return initialState;
    }
}
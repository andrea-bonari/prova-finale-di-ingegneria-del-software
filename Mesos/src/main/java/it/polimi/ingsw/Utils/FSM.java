package it.polimi.ingsw.Utils;

import java.util.HashMap;
import java.util.Map;


/**
 * Generic thread-safe FSM interface. This abstract class provides the interface for an easily
 * integrable Finite State Machine
 * @param <T> Generic type. It represents a subclass of the State object.
 */
public abstract class FSM <T extends State<?>> {

    private final T initialState;
    private final T finalState;
    private T currentState;

    /**
     * Map of transitions. Each transition is not only mapped on the starting and landing
     * state, but also on the event triggering such transition.
     */
    private final Map<T, Map<Class<? extends Event>, T>> transitions = new HashMap<>();


    /**
     * FSM Constructor
     * @param initialState Reset state of the FSM
     * @param finalState Last state possible of the FSM
     */
    public FSM (T initialState, T finalState) {
        this.initialState = initialState;
        this.finalState = finalState;
        this.currentState = initialState;
    }

    /**
     * Add a transition to the FSM
     * @param from Initial state
     * @param to Landing state
     */
    public synchronized void addTransition(T from, Class<? extends Event> eventType,T to) {
        transitions.computeIfAbsent(from, k -> new HashMap<>()).put(eventType, to);
    }


    /**
     * Method to handle event, to use with the eventBroker
     * @param e Event to handle
     */
    public synchronized void handleEvent(Event e) {
        Map<Class<? extends Event>, T> possibleTransitions = transitions.get(currentState);

        if (possibleTransitions != null) {
            T nextState = possibleTransitions.get(e.getClass());

            if (nextState != null) {
                currentState.onExit();
                currentState = nextState;
                currentState.onEntry();
            }
        }
    }


    /**
     * Method to transition from one state to the other
     * @param landing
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
    public synchronized T getFinalState() { return finalState; }

}

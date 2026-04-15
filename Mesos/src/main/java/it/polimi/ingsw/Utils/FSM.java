package it.polimi.ingsw.Utils;

import java.util.HashMap;
import java.util.Map;


// TODO Write eventBroker

public abstract class FSM <T extends State<?>> {

    private final T initialState;
    private T finalState;
    private T currentState;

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
    public void addTransition(T from, Class<? extends Event> eventType,T to) {
        transitions.computeIfAbsent(from, k -> new HashMap<>()).put(eventType, to);
    }


    /**
     * Method to handle event, to use with the eventBroker
     * @param e Event to handle
     */
    public void handleEvent(<? extends Event> e) {
        Map<Class<? extends Event>, T> possibleTransitions = transitions.get(currentState);

        if (possibleTransitions != null) {
            T nextState = possibleTransitions.get(e.getClass());

            if (nextState != null) {
                // Could call onEntry() and onExit();
                currentState = nextState;
            }
        }
    }


    /**
     * Method to transition from one state to the other
     * @param landing
     */
    public void transition(T landing) {
        currentState = landing;
    }

    /**
     * Reset the FSM to its initial state (Shouldn't be needed, but I put it anyway)
     */
    public void reset() {
        currentState = initialState;
    }



    /**
     * Getter methods just for utility
     */
    public T getCurrentState() { return currentState; }
    public T getInitialState() { return initialState; }
    public T getFinalState() { return finalState; }

}

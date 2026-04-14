package it.polimi.ingsw.Utils;

import java.util.Map;

public abstract class FSM <T extends State, S extends State> {

    private State initialState;
    private State finalState;

    // IDK if i need this
    private Map<? extends State, ? extends State> transitions;
    private State currentState;

    public FSM (T initialState, S finalState) {
        this.initialState = initialState;
        this.finalState = finalState;
    }

    public FSM (T initialState, S finalState,Map<? extends State, ? extends State> transitions) {
        this.initialState = initialState;
        this.finalState = finalState;
        this.transitions = transitions;
    }


/*
    public handleEvent(<? extends Event> e) {

    }
*/

    public void transition(State landingState) {
        // TODO Add state callback if needed
        //currentState = transitions.get(landingState);
        currentState = landingState;
    }

    public void reset() {
        currentState = initialState;
    }


    public State getCurrentState() { return currentState; }

    public State getInitialState() { return initialState; }

    public State getFinalState() { return finalState; }

}

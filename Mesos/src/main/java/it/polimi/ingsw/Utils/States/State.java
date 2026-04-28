package it.polimi.ingsw.Utils.States;


/**
 * Abstract class of the State. Needed by the FSM.
 * @param <T> Generic argument representing the context of the state.
 */
public abstract class State <T> {
    protected T context;

    /**
     * Class constructor
     * @param context Context to be passed
     */
    public State(T context) {
        this.context = context;
    }


    /**
     * Method to execute when the FSM enters this state
     */
    public void onEntry() {};

    /**
     * Method to execute when the FSM exits this state
     */
    public void onExit() {};


    public T getContext() { return context; }
}

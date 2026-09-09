package it.polimi.ingsw.utils.states;


/**
 * Base class for states used by the FSM.
 *
 * @param <T> type of the shared state context
 */
public abstract class State<T> {
    protected T context;

    /**
     * Creates a state with the provided context.
     *
     * @param context shared context object
     */
    public State(T context) {
        this.context = context;
    }

    /**
     * Hook invoked when the FSM enters this state.
     */
    public void onEntry() {
    }

    ;

    /**
     * Hook invoked when the FSM exits this state.
     */
    public void onExit() {
    }

    ;

    /**
     * Returns the context associated with this state.
     *
     * @return state context
     */
    public T getContext() {
        return context;
    }
}

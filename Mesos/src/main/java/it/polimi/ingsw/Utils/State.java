package it.polimi.ingsw.Utils;

public abstract class State <T> {
    protected T context;

    public State(T context) {
        this.context = context;
    }

    public void onEntry() {};
    public void onExit() {};

    public T getContext() { return context; }
}

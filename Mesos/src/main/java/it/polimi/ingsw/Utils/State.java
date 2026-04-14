package it.polimi.ingsw.Utils;

public abstract class State <T> {
    T context;

    public State(T context) {
        this.context = context;
    }
}

package it.polimi.ingsw.utils.states;

import it.polimi.ingsw.controller.Controller;
import it.polimi.ingsw.events.handlers.EventBroker;

/**
 * State in which the game waits for enough players to join and be ready.
 */
public class WaitingForPlayersState extends State<Controller> {

    EventBroker<?> gameEventBroker;

    /**
     * Creates the waiting-for-players state.
     *
     * @param controller      game controller context
     * @param gameEventBroker event broker associated with the game lifecycle
     */
    public WaitingForPlayersState(Controller controller, EventBroker<?> gameEventBroker) {
        super(controller);
        this.gameEventBroker = gameEventBroker;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "WaitingForPlayersState";
    }
}

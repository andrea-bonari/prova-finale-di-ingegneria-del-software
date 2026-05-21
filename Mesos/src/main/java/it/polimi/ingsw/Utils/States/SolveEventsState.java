package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.Handlers.EventBroker;

/**
 * State that resolves pending event cards and advances to the next round.
 */
public class SolveEventsState extends State<Controller> {

    private final EventBroker<?> gameEventBroker;

    /**
     * Creates the solve-events state.
     *
     * @param controller game controller context
     * @param gameEventBroker event broker associated with the game lifecycle
     */
    public SolveEventsState(Controller controller, EventBroker<?> gameEventBroker) {
        super(controller);
        this.gameEventBroker = gameEventBroker;
    }

    /**
     * Advances the game when this state is entered.
     */
    @Override
    public void onEntry() {
        context.nextRound();
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return true;
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return  "SolveEventsState";
    }

}



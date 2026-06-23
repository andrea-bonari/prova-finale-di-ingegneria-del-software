package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;

/**
 * State that resolves pending event cards and advances to the next round.
 */
public class SolveEventsState extends State<Controller> {

    /**
     * Creates the solve-events state.
     *
     * @param controller game controller context
     */
    public SolveEventsState(Controller controller) {
        super(controller);
    }

    /**
     * Advances the game when this state is entered.
     */
    @Override
    public void onEntry() {
        context.nextRound();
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
        return  "SolveEventsState";
    }

}



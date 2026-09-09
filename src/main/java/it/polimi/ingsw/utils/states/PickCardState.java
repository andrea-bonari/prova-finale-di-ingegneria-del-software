package it.polimi.ingsw.utils.states;

import it.polimi.ingsw.controller.Controller;

/**
 * State in which players resolve card-picking actions.
 */
public class PickCardState extends State<Controller> {

    public static final String STATE_NAME = "PickCardState";

    /**
     * Creates the pick-card state.
     *
     * @param controller game controller context
     */
    public PickCardState(Controller controller) {
        super(controller);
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
        return "PickCardState";
    }

}

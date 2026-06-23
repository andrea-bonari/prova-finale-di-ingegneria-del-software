package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;

/**
 * State in which the current player chooses where to place the totem.
 */
public class TotemPlacingState extends State<Controller> {

	public static final String STATE_NAME="TotemPlacingState";

    /**
     * Creates the totem-placing state.
     *
     * @param controller game controller context
     */
    public TotemPlacingState(Controller controller) {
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
        return  "TotemPlacingState";
    }
}

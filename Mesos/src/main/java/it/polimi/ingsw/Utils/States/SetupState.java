package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;

/**
 * Game setup state.
 * <p>
 * On entry, starts the game initialization flow through the controller.
 */
public class SetupState extends State<Controller> {

    /**
     * Creates the setup state.
     *
     * @param controller game controller context
     */
    public SetupState(Controller controller) {
        super(controller);
    }

    /**
     * Starts the game setup actions when entering this state.
     */
    @Override
    public void onEntry() {
        context.startGame();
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
        return  "SetupState";
    }

}

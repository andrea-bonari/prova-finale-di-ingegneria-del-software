package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.Handlers.EventBroker;

/**
 * Game setup state.
 * <p>
 * On entry, starts the game initialization flow through the controller.
 */
public class SetupState extends State<Controller> {

    private final EventBroker<?> gameEventBroker;

    /**
     * Creates the setup state.
     *
     * @param controller game controller context
     * @param gameEventBroker event broker associated with the game lifecycle
     */
    public SetupState(Controller controller, EventBroker<?> gameEventBroker) {
        super(controller);
        this.gameEventBroker = gameEventBroker;
    }

    /**
     * Starts the game setup actions when entering this state.
     */
    @Override
    public void onEntry() {
        context.startGame();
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
        return  "SetupState";
    }

}

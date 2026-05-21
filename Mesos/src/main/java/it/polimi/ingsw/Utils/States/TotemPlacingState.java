package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.Handlers.EventBroker;

/**
 * State in which the current player chooses where to place the totem.
 */
public class TotemPlacingState extends State<Controller> {

    private final EventBroker<?> gameEventBroker;

	public static final String STATE_NAME="TotemPlacingState";

    /**
     * Creates the totem-placing state.
     *
     * @param controller game controller context
     * @param gameEventBroker event broker associated with the game lifecycle
     */
    public TotemPlacingState(Controller controller, EventBroker<?> gameEventBroker) {
        super(controller);
        this.gameEventBroker = gameEventBroker;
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
        return  "TotemPlacingState";
    }
}

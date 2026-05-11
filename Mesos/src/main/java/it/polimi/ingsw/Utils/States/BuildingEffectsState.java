package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.Handlers.EventBroker;

/**
 * State dedicated to resolving building effects triggered in the current turn.
 */
public class BuildingEffectsState extends State<Controller> {

    EventBroker<?> gameEventBroker;

    /**
     * Creates the building-effects state.
     *
     * @param controller game controller context
     * @param gameEventBroker event broker associated with the game lifecycle
     */
    public BuildingEffectsState(Controller controller, EventBroker<?> gameEventBroker) {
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
        return "BuildingEffectsState";
    }
}

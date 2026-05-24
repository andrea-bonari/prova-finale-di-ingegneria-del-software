package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.Handlers.EventBroker;

/**
 * Final state reached when the game ends.
 */
public class EndGameState extends State<Controller> {

    private EventBroker<?> gameEventBroker;

    /**
     * Creates the end-game state.
     *
     * @param controller game controller context
     * @param gameEventBroker event broker associated with the game lifecycle
     */
    public EndGameState(Controller controller, EventBroker<?> gameEventBroker) {
        super(controller);
        this.gameEventBroker = gameEventBroker;
    }

    @Override
    public void onEntry() {
//        context.endGame();
        context.updateDB();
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
        return  "EndGameState";
    }
}

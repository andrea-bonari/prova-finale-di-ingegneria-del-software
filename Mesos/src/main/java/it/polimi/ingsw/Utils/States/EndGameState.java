package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.GameUpdatedEvent;
import it.polimi.ingsw.Events.Handlers.EventBroker;

public class EndGameState extends State<Controller> {

    private EventBroker gameEventBroker;

    public EndGameState(Controller controller, EventBroker gameEventBroker) {
        super(controller);
        this.gameEventBroker = gameEventBroker;
    }


    @Override
    public void onEntry() {

    }

    @Override
    public void onExit() {
        gameEventBroker.publish(new GameUpdatedEvent("server", context.gameSnapshot()));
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
}

package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.Handlers.EventBroker;

public class PickCardState extends State<Controller> {

    EventBroker gameEventBroker;

    public PickCardState(Controller controller, EventBroker gameEventBroker) {
        super(controller);
        this.gameEventBroker = gameEventBroker;
    }

    @Override
    public void onEntry() {
    }


    @Override
    public void onExit() {
    }
}

package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.Handlers.EventBroker;

public class TotemPlacingState extends State<Controller> {

    private final EventBroker eventBroker;

    public TotemPlacingState(Controller controller, EventBroker broker) {
        super(controller);
        this.eventBroker = broker;
    }

    @Override
    public void onEntry() {

    }

    @Override
    public void onExit() {

    }
}

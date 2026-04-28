package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.Handlers.EventBroker;
import it.polimi.ingsw.Events.StartGameEvent;

public class SetupState extends State<Controller> {

    private final EventBroker gameEventBroker;

    public SetupState(Controller controller, EventBroker gameEventBroker) {
        super(controller);
        this.gameEventBroker = gameEventBroker;
    }

    @Override
    public void onEntry() {
        context.startGame();
    }

    @Override
    public void onExit() {
        gameEventBroker.publish(new StartGameEvent("Server"));
    }

}

package it.polimi.ingsw.Events.Handlers;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.*;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Utils.FSM;
import it.polimi.ingsw.Utils.States.*;

public class GameFSM extends FSM <State<Controller>> {

    public GameFSM(Controller controller, GameEventBroker broker) {
        super(new WaitingForPlayersState(controller, broker));

        WaitingForPlayersState waiting = new WaitingForPlayersState(controller, broker);

        addTransition(waiting, AddPlayerEvent.class,
                e -> {
                    controller.addPlayer(new Player(e.getSenderID(), e.getNickname()));
                    return new WaitingForPlayersState(controller, broker);
                });

        addTransition(waiting, StartGameEvent.class, e -> new SetupState(controller, broker));

    }
}

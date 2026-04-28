package it.polimi.ingsw.Events.Handlers;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.*;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Utils.FSM;
import it.polimi.ingsw.Utils.States.*;

public class GameFSM extends FSM <State<Controller>> {

    public GameFSM(Controller controller, GameEventBroker broker) {
        super(new WaitingForPlayersState(controller, broker));

        // Adding transitions to the FSM. This allows for type-safe operations on the istances of the States

        WaitingForPlayersState waiting = new WaitingForPlayersState(controller, broker);
        addTransition(waiting, AddPlayerEvent.class,
                e -> {
                    controller.addPlayer(new Player(e.getSenderID(), e.getNickname()));
                    return new WaitingForPlayersState(controller, broker);
                });
        addTransition(waiting, StartGameEvent.class, e -> new SetupState(controller, broker));

        SetupState setup = new SetupState(controller, broker);
        addTransition(setup, PlaceTotemEvent.class, e -> new TotemPlacingState(controller, broker));


        TotemPlacingState totem = new TotemPlacingState(controller, broker);
        addTransition(totem, TakeCardsEvent.class, e -> new PickCardState(controller, broker));


        PickCardState pickCard = new PickCardState(controller, broker);
        addTransition(pickCard, BuildingEffectsEvent.class, e -> new BuildingEffectsState(controller, broker));

        BuildingEffectsState buildingEffects = new BuildingEffectsState(controller, broker);
        addTransition(buildingEffects, ResolveEvent.class, e -> new SolveEventsState(controller, broker));

        SolveEventsState solveEvent = new SolveEventsState(controller, broker);
        addTransition(solveEvent, EndGameEvent.class, e -> new EndGameState(controller, broker));

        addTransition(solveEvent, PlaceTotemEvent.class, e -> new TotemPlacingState(controller, broker));

    }
}

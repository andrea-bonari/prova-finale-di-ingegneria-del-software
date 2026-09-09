package it.polimi.ingsw.events.handlers;

import it.polimi.ingsw.controller.Controller;
import it.polimi.ingsw.events.*;
import it.polimi.ingsw.utils.FSM;
import it.polimi.ingsw.utils.states.*;

/**
 * Finite State Machine (FSM) for managing the game states and transitions based on events. It implements the EventListener interface to process incoming events and transition between different game states accordingly.
 * <p>
 * The GameFSM class is responsible for handling the flow of the game by transitioning between various states such as WaitingForPlayersState, SetupState, TotemPlacingState, PickCardState, SolveEventsState, and EndGameState based on the events received.
 */
public class GameFSM extends FSM<State<Controller>> implements EventListener {

    /**
     * Constructor for the GameFSM class. Initializes the FSM with the initial state and subscribes to relevant events from the GameEventBroker.
     *
     * @param controller The controller instance that manages the game logic and interactions.
     * @param broker     The GameEventBroker instance that handles event publishing and subscription for game events.
     */
    public GameFSM(Controller controller, GameEventBroker broker) {
        super(new WaitingForPlayersState(controller, broker));

        // Subscribing to the broker
        broker.subscribe(this, AddPlayerEvent.class, EndGameEvent.class,
                PlaceTotemEvent.class, ResolveEvent.class, StartGameEvent.class,
                TakeCardsEvent.class);

        // Adding transitions to the FSM. This allows for type-safe operations on the instances of the States
        WaitingForPlayersState waiting = new WaitingForPlayersState(controller, broker);
        addTransition(waiting, AddPlayerEvent.class, e -> {
            return new WaitingForPlayersState(controller, broker);
        });

        addTransition(waiting, StartGameEvent.class, e -> new SetupState(controller));

        SetupState setup = new SetupState(controller);
        addTransition(setup, PlaceTotemEvent.class, e -> new TotemPlacingState(controller));

        TotemPlacingState totem = new TotemPlacingState(controller);
        addTransition(totem, TakeCardsEvent.class, e -> new PickCardState(controller));

        PickCardState pickCard = new PickCardState(controller);
        addTransition(pickCard, ResolveEvent.class, e -> new SolveEventsState(controller));

        SolveEventsState solveEvent = new SolveEventsState(controller);
        addTransition(solveEvent, EndGameEvent.class, e -> new EndGameState(controller));

        addTransition(solveEvent, PlaceTotemEvent.class, e -> new TotemPlacingState(controller));
    }

    public synchronized void processEvent(Event event) {
        handleEvent(event);
    }
}
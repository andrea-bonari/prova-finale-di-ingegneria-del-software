package it.polimi.ingsw.events.handlers;

import it.polimi.ingsw.controller.Controller;
import it.polimi.ingsw.events.*;
import it.polimi.ingsw.model.Game;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.utils.states.EndGameState;
import it.polimi.ingsw.utils.states.PickCardState;
import it.polimi.ingsw.utils.states.TotemPlacingState;
import it.polimi.ingsw.utils.states.WaitingForPlayersState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static junit.framework.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class GameFSMTest {

    private Game game;
    private GameFSM fsm;
    private GameEventBroker broker;
    private Controller controller;


    @BeforeEach
    void setUp() {
        game = new Game();
        broker = new GameEventBroker();
        controller = new Controller(game, broker);
        fsm = new GameFSM(controller, broker);
        controller.setGameFSM(fsm);
        controller.setMaxPlayers(2);
    }

    @AfterEach
    void reset() {
        fsm.reset();
    }

    /**
     * Test initial state of the FSM
     */
    @Test
    void initialState() {
        assertInstanceOf(WaitingForPlayersState.class, fsm.getCurrentState());
    }

    /**
     * Initial State equals current state before any transitions
     */
    @Test
    void initialStateCurrentState() {
        assertEquals(fsm.getInitialState().getClass(), fsm.getCurrentState().getClass());
    }


    /**
     * When a player is added, the state is always WaitingForPlayers
     */
    @Test
    void addPlayerEventTransition() {
        broker.publish(new AddPlayerEvent("Numa", "Pompilio"));
        assertInstanceOf(WaitingForPlayersState.class, fsm.getCurrentState());
    }

    /**
     * Transition from WaitingForPlayers to Setup
     */
    @Test
    void startGameEventFallthrough() {
        controller.addPlayer(new Player("Servo", "Tullio"));
        controller.addPlayer(new Player("Tarquinio", "Prisco"));
        fsm.processEvent(new StartGameEvent("test"));
        assertInstanceOf(TotemPlacingState.class, fsm.getCurrentState());
    }


    /**
     * Transition from Setup to TotemPlacing
     */
    @Test
    void totemPlacingEventTransition() {
        controller.addPlayer(new Player("Tarquinio", "il Superbo"));
        controller.addPlayer(new Player("Romolo", "e basta"));
        broker.publish(new StartGameEvent("test"));
        assertInstanceOf(TotemPlacingState.class, fsm.getCurrentState());
    }


    /**
     * Transition from TotemPlacingState to PickCard
     */
    @Test
    void pickCardEventTransition() {
        controller.addPlayer(new Player("Tullo", "Ostilio"));
        controller.addPlayer(new Player("Francesco", "Totti"));
        broker.publish(new StartGameEvent("test"));
        broker.publish(new TakeCardsEvent("test"));
        assertInstanceOf(PickCardState.class, fsm.getCurrentState());
    }

    /**
     * Transition from TakeCards to SolveEvents
     */
    @Test
    void solveEventsTransition() {
        controller.addPlayer(new Player("Darth", "Vader"));
        controller.addPlayer(new Player("Luke", "Skywalker"));
        broker.publish(new StartGameEvent("test"));
        broker.publish(new TakeCardsEvent("test"));
        broker.publish(new ResolveEvent("test"));
        assertInstanceOf(TotemPlacingState.class, fsm.getCurrentState());
    }

    /**
     * Transition from SolveEvents to EndGame
     */
    @Test
    void EndGameTransition() {
        controller.addPlayer(new Player("Darth", "Maul"));
        controller.addPlayer(new Player("General", "Grevius"));
        broker.publish(new StartGameEvent("test"));
        broker.publish(new TakeCardsEvent("test"));
        game.setCurrentRound(10);
        broker.publish(new ResolveEvent("test"));
        assertInstanceOf(EndGameState.class, fsm.getCurrentState());
    }


    /**
     * Transition from SolveEvents to TotemPlacing (The FSM did correctly a loop)
     */
    @Test
    void placeTotemEventTransition() {
        controller.addPlayer(new Player("Darth", "Vader"));
        controller.addPlayer(new Player("Luke", "Skywalker"));
        broker.publish(new StartGameEvent("test"));
        broker.publish(new TakeCardsEvent("test"));
        broker.publish(new ResolveEvent("test"));
        broker.publish(new PlaceTotemEvent("test"));
        assertInstanceOf(TotemPlacingState.class, fsm.getCurrentState());
    }


    /**
     * Overcoming a full loop and starting another one
     */
    @Test
    void startNewLoop() {
        controller.addPlayer(new Player("RD", "D2"));
        controller.addPlayer(new Player("Han", "Solo"));
        broker.publish(new StartGameEvent("test"));
        broker.publish(new TakeCardsEvent("test"));
        broker.publish(new ResolveEvent("test"));
        broker.publish(new PlaceTotemEvent("test"));
        broker.publish(new TakeCardsEvent("test"));

        assertInstanceOf(PickCardState.class, fsm.getCurrentState());
    }


    /**
     * Random events should not disrupt transition order
     */
    @Test
    void randomInvalidTransition0() {
        controller.addPlayer(new Player("Master", "Yoda"));
        controller.addPlayer(new Player("Obi", "Wan"));
        broker.publish(new StartGameEvent("test"));

        assertInstanceOf(TotemPlacingState.class, fsm.getCurrentState());
    }

    /**
     * Random events should not disrupt transition order
     */
    @Test
    void randomInvalidTransition1() {
        controller.addPlayer(new Player("Frodo", "Baggins"));
        controller.addPlayer(new Player("Gandalf", "The Grey"));
        broker.publish(new EndGameEvent("test"));
        assertInstanceOf(WaitingForPlayersState.class, fsm.getCurrentState());
    }

    /**
     * Random events should not disrupt transition order
     */
    @Test
    void randomInvalidTransition2() {
        controller.addPlayer(new Player("Pippin", "Tuc"));
        controller.addPlayer(new Player("Sauron's", "Eye"));
        broker.publish(new StartGameEvent("test"));
        broker.publish(new TakeCardsEvent("test"));
        broker.publish(new StartGameEvent("test"));

        assertInstanceOf(PickCardState.class, fsm.getCurrentState());
    }

    /**
     * Concurrently adding players should not result in undefined behaviour
     */
    @Test
    void concurrentAdding() {
        controller.setMaxPlayers(4);

        Thread t1 = new Thread(() -> {
            controller.addPlayer(new Player("Gandalf", "The Gray"));
            controller.addPlayer(new Player("Sauron's", "Eye"));
        });

        Thread t2 = new Thread(() -> {
            controller.addPlayer(new Player("Saruman", "ciao"));
            controller.addPlayer(new Player("arrivederci", "e grazie"));
        });

        t1.start();
        t2.start();
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        assertInstanceOf(WaitingForPlayersState.class, fsm.getCurrentState());
    }

}
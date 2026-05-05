package it.polimi.ingsw.Events.Handlers;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.*;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Utils.States.*;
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


    /**
     * Note: fsm = new GameFSM(null, broker); WILL CHANGE
     * CHICKEN-EGG SITUATION BECAUSE SOMETIMES I'M COOKED
     */
    @BeforeEach
    void setUp() {
        game = new Game();
        broker = new GameEventBroker();
        controller = new Controller(game, broker);
        fsm = new GameFSM(controller, broker);
        controller.setGameFSM(fsm);

        broker.subscribe(fsm, AddPlayerEvent.class, BuildingEffectsEvent.class, EndGameEvent.class,
                GameUpdatedEvent.class, PlaceTotemEvent.class, ResolveEvent.class, StartGameEvent.class,
                TakeCardsEvent.class);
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
        controller.addPlayer(new Player("Tullo", "Ostilio"));
        broker.publish(new StartGameEvent("test"));
        broker.publish(new TakeCardsEvent("test"));
        assertInstanceOf(PickCardState.class, fsm.getCurrentState());
    }

    /**
     * Transition from PickCard to BuildingEffects
     */
    @Test
    void buildingEffectsEventTransition() {
        controller.addPlayer(new Player("basta coi", "re di roma"));
        controller.addPlayer(new Player("Imperatore", "Palpatine"));
        broker.publish(new StartGameEvent("test"));
        broker.publish(new TakeCardsEvent("test"));
        broker.publish(new BuildingEffectsEvent("test"));
        assertInstanceOf(BuildingEffectsState.class, fsm.getCurrentState());
    }

}
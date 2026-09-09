package it.polimi.ingsw.controller;

import it.polimi.ingsw.dtos.GameDTO;
import it.polimi.ingsw.events.handlers.GameEventBroker;
import it.polimi.ingsw.events.handlers.GameFSM;
import it.polimi.ingsw.events.ResolveEvent;
import it.polimi.ingsw.events.StartGameEvent;
import it.polimi.ingsw.events.TakeCardsEvent;
import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.model.Game;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.utils.states.EndGameState;
import it.polimi.ingsw.utils.states.PickCardState;
import it.polimi.ingsw.utils.states.TotemPlacingState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.*;


/**
 * Test Suite for the Controller
 */
public class ControllerTest {
    private Game game;
    private Controller controller;
    private GameFSM gameFSM;
    private GameEventBroker gameEventBroker;

    /**
     * Setup necessary before each test - Initializes a new Game, EventBroker, FSM and Controller
     */
    @BeforeEach
    void setup() {
        game = new Game();
        gameEventBroker = new GameEventBroker();
        controller = new Controller(game, gameEventBroker);
        gameFSM = new GameFSM(controller, gameEventBroker);
        controller.setGameFSM(gameFSM);
    }


    /**
     * Test adding players to the game
     *
     * @param n number of players to add
     */
    private void addPlayers(int n) {
        for (int i = 0; i < n; i++)
            controller.addPlayer(new Player("P" + i, "Player" + i));
    }

    /**
     * Reach phase one -> note: this naming is deprecated
     *
     * @param n number of players
     */
    private void reachPhaseOne(int n) {
        for (int i = 0; i < n; i++) {
            Player current = controller.getCurrentPlayer();
            controller.placeTotem(current, (char) ('B' + i));
        }
        gameEventBroker.publish(new TakeCardsEvent("Test"));
    }


    /**
     * Test adding a player
     */
    @Test
    void testAddPlayer() {
        Player p = new Player("P1", "Player1");
        controller.addPlayer(p);

        assertEquals(1, game.getPlayers().size());
        assertTrue(game.getPlayers().contains(p));
    }


    /**
     * Test adding a duplicate player
     */
    @Test
    void addDuplicatePlayerTest() {
        Player p = new Player("P1", "Player1");
        controller.addPlayer(p);

        assertThrows(PlayerAlreadyInGameException.class, () -> controller.addPlayer(p));
    }

    /**
     * Tests adding too many players
     */
    @Test
    void addSixthPlayerTest() {
        addPlayers(5);

        assertThrows(InvalidPlayerCountException.class, () -> controller.addPlayer(new Player("P6", "Player6")));
    }


    /**
     * Tests adding a player during a game that's already started -> this does not fall into
     * the disconnection scenario
     */
    @Test
    void addPlayerAfterGameStartTest() {
        controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

        assertThrows(InvalidGameStateException.class, () -> controller.addPlayer(new Player("Late", "Late")));
    }


    /**
     * Tests starting the game
     */
    @Test
    void startGameTest() {

        controller.setMaxPlayers(2);
        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

        assert (gameFSM.getCurrentState().getClass().equals(TotemPlacingState.class));
    }


    /**
     * Trying to start a game with no players
     */
    @Test
    void startGameNoPlayerTest() {
        assertThrows(NotEnoughPlayersException.class, () -> gameEventBroker.publish(new StartGameEvent("test")));
    }

    /**
     * Trying to start a game with an insufficient number of players (1)
     */
    @Test
    void startGameLessPlayerTest() {
        addPlayers(1);
        assertThrows(InvalidPlayerCountException.class, () -> gameEventBroker.publish(new StartGameEvent("test")));
    }


    /**
     * Tests trying to start a game twice (invalid transition)
     */
    @Test
    void startGameTwiceTest() {
        controller.setMaxPlayers(2);
        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

        assertThrows(InvalidGameStateException.class, () -> controller.startGame());
    }


    /**
     * Tests next round
     */
    @Test
    void nextRoundTest() {
        controller.setMaxPlayers(2);
        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));
        gameEventBroker.publish(new TakeCardsEvent("test"));
        gameEventBroker.publish(new ResolveEvent("test"));

        assertEquals(2, game.getCurrentRound());
    }

    /**
     * Tests endGame procedure
     */
    @Test
    void endGameTest() {
        controller.setMaxPlayers(2);
        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));
        gameEventBroker.publish(new TakeCardsEvent("test"));
        game.setCurrentRound(10);
        gameEventBroker.publish(new ResolveEvent("test"));

        assert (gameFSM.getCurrentState().getClass().equals(EndGameState.class));
    }


    /**
     * Tests ending the game before starting it (invalid transition)
     */
    @Test
    void endGameBeforeStartTest() {
        controller.setMaxPlayers(2);
        addPlayers(2);

        assertThrows(InvalidGameStateException.class, () -> controller.endGame());
    }


    /**
     * Tests winner evaluation
     * Case with an absolute winner
     */
    @Test
    void singleWinnerTest() {
        controller.setMaxPlayers(2);

        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        controller.addPlayer(p1);
        controller.addPlayer(p2);

        p1.addPrestige(10);
        p2.addPrestige(5);

        gameEventBroker.publish(new StartGameEvent("test"));
        gameEventBroker.publish(new TakeCardsEvent("test"));
        game.setCurrentRound(10);
        gameEventBroker.publish(new ResolveEvent("test"));

        List<Player> winners = controller.getWinners();
        assertEquals(1, winners.size());
        assertTrue(winners.contains(p1));
    }


    /**
     * Tests winner evaluation
     * Case with a tie
     */
    @Test
    void winnersWithTieTest() {
        controller.setMaxPlayers(2);

        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        controller.addPlayer(p1);
        controller.addPlayer(p2);

        p1.addPrestige(10);
        p1.addFood(10);
        p2.addPrestige(10);

        gameEventBroker.publish(new StartGameEvent("test"));
        gameEventBroker.publish(new TakeCardsEvent("test"));
        game.setCurrentRound(10);
        gameEventBroker.publish(new ResolveEvent("test"));

        List<Player> winners = controller.getWinners();
        assertEquals(1, winners.size());
        assertTrue(winners.contains(p1));
    }


    /**
     * Tests the case with multiple winners and also a loser
     */
    @Test
    void multipleWinnerTest() {
        controller.setMaxPlayers(3);

        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");
        Player p3 = new Player("P3", "P3");

        controller.addPlayer(p1);
        controller.addPlayer(p2);
        controller.addPlayer(p3);

        p1.addPrestige(10);
        p2.addPrestige(5);
        p3.addPrestige(10);

        gameEventBroker.publish(new StartGameEvent("test"));
        gameEventBroker.publish(new TakeCardsEvent("test"));
        game.setCurrentRound(10);
        gameEventBroker.publish(new ResolveEvent("test"));

        p1.setFood(10);
        p3.setFood(10);

        List<Player> winners = controller.getWinners();
        assertFalse(winners.isEmpty());
        assertTrue(winners.contains(p1) && winners.contains(p3));
    }


    /**
     * Tests trying to get winners without proper game ending (Invalid state)
     */
    @Test
    void getWinnersBeforeGameEndTest() {
        controller.setMaxPlayers(2);

        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        controller.addPlayer(p1);
        controller.addPlayer(p2);

        p1.addPrestige(10);
        p2.addPrestige(5);

        gameEventBroker.publish(new StartGameEvent("test"));

        assertThrows(InvalidGameStateException.class, () -> controller.getWinners());
    }


    /**
     * Test placing totem
     */
    @Test
    void placeTotemTest() {
        controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

        Player current = controller.getCurrentPlayer();
        controller.placeTotem(current, 'B');

        assertFalse(controller.getPlayerOrder().contains(current));
    }


    /**
     * Test placing totems out of range
     */
    @Test
    void placeTotemOutOfRangeTest() {
        controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

        Player current = controller.getCurrentPlayer();
        assertThrows(IndexOutOfBoundsException.class, () -> controller.placeTotem(current, 'A'));
    }


    /**
     * Test executing an action in the wrong phase (Invalid state)
     */
    @Test
    void executeActionWrongPhase() {
        controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

        Player current = controller.getCurrentPlayer();

        assertThrows(InvalidGameStateException.class, () -> controller.takeCards(current, List.of()));
    }

    /**
     * Test completing an action
     */
    @Test
    void completeActionTest() {
        controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));
        reachPhaseOne(2);

        Player first = controller.getCurrentPlayer();
        gameEventBroker.publish(new TakeCardsEvent("test"));

        controller.takeCards(first, List.of());

        assertNotEquals(first, controller.getCurrentPlayer());
    }

    /**
     * Test trying to take from the upper row
     */
    @Test
    void takeFromUpperTest() {
        controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

        Player player = controller.getCurrentPlayer();
        player.setFood(100);

        controller.placeTotem(player, 'B');

        player = controller.getCurrentPlayer();

        controller.placeTotem(player, 'C');

        String cardID = game.getBoard().getUpperRow().stream()
                .filter(c -> !c.isEvent())
                .map(Card::getId)
                .findFirst()
                .orElse(null);

        gameEventBroker.publish(new TakeCardsEvent("test"));

        player = controller.getCurrentPlayer();
        int tribeBefore = player.getTribe().getCards().size();

        controller.takeCards(player, List.of(cardID));

        assertEquals(tribeBefore + 1, player.getTribe().getCards().size());
    }


    /**
     * Test trying to take from the lower row
     */
    @Test
    void takeFromLowerTest() {
        controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

        Player player = controller.getCurrentPlayer();
        player.setFood(100);

        controller.placeTotem(player, 'B');

        player = controller.getCurrentPlayer();

        controller.placeTotem(player, 'C');

        String cardID = game.getBoard().getLowerRow().stream()
                .filter(c -> !c.isEvent())
                .map(Card::getId)
                .findFirst()
                .orElse(null);

        gameEventBroker.publish(new TakeCardsEvent("test"));

        player = controller.getCurrentPlayer();
        int tribeBefore = player.getTribe().getCards().size();

        controller.takeCards(player, List.of(cardID));

        assertEquals(tribeBefore + 1, player.getTribe().getCards().size());
    }


    /**
     * Test taking an unknown card -> not mapped
     */
    @Test
    void takeUnknownCardTest() {
        controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

        Player player = controller.getCurrentPlayer();
        gameEventBroker.publish(new TakeCardsEvent("test"));

        assertThrows(IllegalArgumentException.class, () -> controller.takeCards(player, List.of("CARD_0")));
    }


    /**
     * Test taking an event card
     */
    @Test
    void takeEventCard() {
        controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

        Player player = controller.getCurrentPlayer();

        String cardID = game.getBoard().getUpperRow().stream()
                .filter(c -> c.isEvent())
                .map(Card::getId)
                .findFirst()
                .orElse(null);
        if (cardID == null)
            return;

        gameEventBroker.publish(new TakeCardsEvent("test"));

        assertThrows(InvalidCardSelectionException.class, () -> controller.takeCards(player, List.of(cardID)));
    }


    /**
     * Test DTO
     */
    @Test
    void getDTOTest1() {
        controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));
        assertEquals(TotemPlacingState.class, gameFSM.getCurrentState().getClass());

        GameDTO dto = controller.gameSnapshot();
        assertEquals("TotemPlacingState", dto.gameState());
    }


    /**
     * Test DTO
     */
    @Test
    void getDTOTest2() {
        controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

        reachPhaseOne(2);

        assertEquals(PickCardState.class, gameFSM.getCurrentState().getClass());

        GameDTO dto = controller.gameSnapshot();
        assertEquals("PickCardState", dto.gameState());
    }
}
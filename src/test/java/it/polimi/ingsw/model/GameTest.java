package it.polimi.ingsw.model;

import it.polimi.ingsw.exceptions.InvalidPlayerCountException;
import it.polimi.ingsw.model.cards.Card;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameTest {

    private static Game game;

    /**
     * Set up before each test
     */
    @BeforeEach
    public void setUpClass() {
        game = new Game();
    }

    /**
     * Tear down after each
     */
    @AfterEach
    public void tearDownClass() {
        game = null;
    }

    /**
     * Tests starting of the game
     */
    @Test
    public void testGameStart() {

        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        game.start();
    }

    /**
     * Try start game without player (path initialization)
     */
    @Test
    public void testGameStartFail1() {
        assertThrows(IllegalArgumentException.class, () -> game.start());
    }

    /**
     * Try start game without less player (path initialization)
     */
    @Test
    public void testGameStartFail2() {

        Player p1 = new Player("P1", "P1");
        game.addPlayer(p1);

        assertThrows(IllegalArgumentException.class, () -> game.start());
    }

    /**
     * Deprecated, FSM came in clutch
     */
    @Test
    public void testGameStartFail3() {

        Player p1 = new Player("P1", "P1");
        game.addPlayer(p1);
        Player p2 = new Player("P2", "P2");
        game.addPlayer(p2);
        Player p3 = new Player("P3", "P3");
        game.addPlayer(p3);
        Player p4 = new Player("P4", "P4");
        game.addPlayer(p4);
        Player p5 = new Player("P5", "P5");
        game.addPlayer(p5);
        Player p6 = new Player("P6", "P6");

        assertThrows(InvalidPlayerCountException.class, () -> game.addPlayer(p6));
    }

    /**
     * Tests next round, also deprecated
     */
    @Test
    void testNextRound() {
        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);
        game.start();

        game.nextRound();

        assertEquals(2, game.getCurrentRound());
    }

    /**
     * Test food distribution upon starting of the game
     */
    @Test
    void initialFoodDistributionTest() {
        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        game.start();

        List<Player> p = game.getPlayers();

        assertTrue(p.get(0).getFood() == 2 && p.get(1).getFood() == 3, "P1 must have 2 food, P2 must have 3 food");
    }

    /**
     * Test next round
     */
    @Test
    void nextRoundTest() {
        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        game.start();

        game.nextRound();

        int upperRowSize = (int) game.getBoard().getUpperRow().stream().filter(card -> !card.isBuilding()).count();

        assertEquals(6, upperRowSize, "Upper row must have 6 cards");
        assertEquals(2, game.getCurrentRound(), "Current round must be 2");
    }


    /**
     * Test ending era transition
     */
    @Test
    void testEraTransition() {
        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        game.start();

        int upperRowBuildingSize = (int) game.getBoard().getUpperRow().stream().filter(Card::isBuilding).count();

        //with 2 players, era change on the 3rd round
        game.nextRound();
        game.nextRound();

        int lowerRowBuildingSize = (int) game.getBoard().getLowerRow().stream().filter(Card::isBuilding).count();

        assertEquals(lowerRowBuildingSize, upperRowBuildingSize);
    }

    /**
     * Test taking from upper row
     */
    @Test
    void takeFromUpperTest1() {
        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        game.start();

        List<Card> cards = game.getBoard().getUpperRow();
        int initialSize = cards.size();

        Card c = cards.stream()
                .filter(card -> !card.isBuilding() && !card.isEvent())
                .findFirst()
                .orElseThrow(() -> new AssertionError("No tribe card found"));

        game.takeFromUpperRow(p1, cards.indexOf(c));

        assertEquals(initialSize - 1, game.getBoard().getUpperRow().size());
    }


    /**
     * Test taking from upper row
     */
    @Test
    void takeFromUpperTest2() {
        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        game.start();

        assertThrows(IndexOutOfBoundsException.class, () -> game.takeFromUpperRow(p1, -1));
    }

    /**
     * Test taking from lower row
     */
    @Test
    void takeFromLowerTest1() {
        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        game.start();

        List<Card> cards = game.getBoard().getLowerRow();
        int initialSize = cards.size();

        Card c = cards.stream()
                .filter(card -> !card.isBuilding() && !card.isEvent())
                .findFirst()
                .orElseThrow(() -> new AssertionError("No tribe card found"));

        game.takeFromLowerRow(p1, cards.indexOf(c));

        assertEquals(initialSize - 1, game.getBoard().getLowerRow().size());
    }


    /**
     * Test taking from lower row
     */
    @Test
    void takeFromLowerTest2() {
        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        game.start();

        assertThrows(IndexOutOfBoundsException.class, () -> game.takeFromLowerRow(p1, -1));
    }
}
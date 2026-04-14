package it.polimi.ingsw.Model;

// TODO restringi include
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import it.polimi.ingsw.Enums.GameState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameTest {

    private static Game game;

    @BeforeEach
    public void setUpClass() {
        game = new Game();
    }
    @AfterEach
    public void tearDownClass() {
        game = null;
    }

    @Test
    public void testGameState() {
        game.setCurrentState(GameState.SETUP);
        assertEquals(GameState.SETUP, game.getCurrentState());
    }

    @Test
    public void testGamePhase() {
        game.setCurrentPhase(1);
        assertEquals(1, game.getCurrentPhase());
    }

    @Test
    public void testGamePhase2() {
        game.setCurrentPhase(2);
    }

    @Test
    public void testGameStart() {
        game.setCurrentState(GameState.SETUP);

        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        game.start();
    }

    @Test
    public void testGameStartFail1() {
        game.setCurrentState(GameState.PLAYING);

        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            game.start();
        });
        assertEquals("You can only start a game in SETUP mode. You are now in " + game.getCurrentState() + " mode", exception.getMessage());
    }

    @Test
    public void testGameStartFail2() {
        game.setCurrentState(GameState.END);

        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            game.start();
        });
        assertEquals("You can only start a game in SETUP mode. You are now in " + game.getCurrentState() + " mode", exception.getMessage());
    }

    @Test
    public void testGameStartFail3() {
        game.setCurrentState(GameState.SETUP);

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            game.start();
        });
        assertEquals("Need players to start the game", exception.getMessage());
    }

    @Test
    public void testGameStartFail4() {
        game.setCurrentState(GameState.SETUP);

        Player p1 = new Player("P1", "P1");
        game.addPlayer(p1);

        Exception e =assertThrows(IllegalStateException.class, () -> {
            game.start();
        });
        assertEquals("Player number must be between 2 and 5", e.getMessage());
    }

    @Test
    public void testGameStartFail5() {
        game.setCurrentState(GameState.SETUP);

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
        game.addPlayer(p6);

        Exception e =assertThrows(IllegalStateException.class, () -> {
            game.start();
        });
        assertEquals("Player number must be between 2 and 5", e.getMessage());
    }

    @Test
    public void testGameSetupFail1() {
        game.setCurrentState(GameState.PLAYING);

        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        Exception e =assertThrows(IllegalStateException.class, () -> {
            game.setup();
        });

        assertEquals("You can only setup a game in SETUP mode.", e.getMessage());

    }

    @Test
    public void testGameSetupFail() {
        game.setCurrentState(GameState.SETUP);

        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        game.setup();

        assertEquals(game.getCurrentState(), GameState.SETUP);
        assertEquals(game.getPlayers().size(), 2);

        for (Player p : game.getPlayers()) {
            assert(p.equals(p1) || p.equals(p2));
        }
    }

    @Test
    public void testGameRoundFail1() {
        game.setCurrentState(GameState.SETUP);

        Player p1 = new Player("P1", "P1");
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p1);
        game.addPlayer(p2);

        Exception e =assertThrows(IllegalStateException.class, () -> {
            game.nextRound();
        });
        assertEquals("You can only round a game in SETUP mode.", e.getMessage());
    }
}

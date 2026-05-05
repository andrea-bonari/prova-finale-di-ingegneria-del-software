package it.polimi.ingsw.Model;

// TODO restringi include
import it.polimi.ingsw.Exceptions.InvalidGameStateException;
import it.polimi.ingsw.Exceptions.PlayerAlreadyInGameException;
import it.polimi.ingsw.Model.Cards.Character.BuilderCard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

	/* Need card loader from json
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
    }*/

	@Test
	void testAddPlayerDuplicate()
	{
		Player p1=new Player("P1", "P1");
		game.addPlayer(p1);

		assertThrows(PlayerAlreadyInGameException.class, () -> game.addPlayer(p1));
	}

	@Test
	void testGetWinnerSingleWinner()
	{
		Player p1=new Player("P1", "P1");
		Player p2=new Player("P2", "P2");

		game.addPlayer(p1);
		game.addPlayer(p2);

		p1.addPrestige(10);
		p2.addPrestige(5);

		List<Player> winners=game.getWinners();

		assertEquals(1, winners.size());
		assertTrue(winners.contains(p1));
	}

	@Test
	void testGetWinnersWithTie()
	{
		Player p1=new Player("P1", "P1");
		Player p2=new Player("P2", "P2");

		game.addPlayer(p1);
		game.addPlayer(p2);

		p1.addPrestige(10);
		p1.addFood(10);
		p2.addPrestige(10);

		List<Player> winners=game.getWinners();

		assertEquals(1, winners.size());
		assertTrue(winners.contains(p1));
	}

	@Test
	void testGetWinnersWithMultipleWinners()
	{
		Player p1=new Player("P1", "P1");
		Player p2=new Player("P2", "P2");

		game.addPlayer(p1);
		game.addPlayer(p2);

		p1.addPrestige(10);
		p2.addPrestige(10);

		List<Player> winners = game.getWinners();

		assertFalse(winners.isEmpty());
		assertTrue(winners.contains(p1) && winners.contains(p2));
	}

	@Test
	void testNextRound()
	{
		Player p1=new Player("P1", "P1");
		Player p2=new Player("P2", "P2");

		game.addPlayer(p1);
		game.addPlayer(p2);
		game.start();

		game.nextRound();

		assertEquals(2, game.getCurrentRound());
	}

	@Test
	void testLastRound()
	{
		Player p1=new Player("P1", "P1");
		Player p2=new Player("P2", "P2");

		p1.addToTribe(new BuilderCard(1, "C1", 2, 0, 2));

		game.addPlayer(p1);
		game.addPlayer(p2);
		game.start();

		game.end();

		assertEquals(2, game.getWinners().getFirst().getPrestigePoint());
	}
}
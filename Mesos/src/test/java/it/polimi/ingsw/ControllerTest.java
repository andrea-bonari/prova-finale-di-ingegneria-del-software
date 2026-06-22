package it.polimi.ingsw;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.Events.Handlers.GameEventBroker;
import it.polimi.ingsw.Events.Handlers.GameFSM;
import it.polimi.ingsw.Events.ResolveEvent;
import it.polimi.ingsw.Events.StartGameEvent;
import it.polimi.ingsw.Events.TakeCardsEvent;
import it.polimi.ingsw.Exceptions.*;
import it.polimi.ingsw.Model.Cards.Building.onEndRoundEffect;
import it.polimi.ingsw.Model.Cards.BuildingCard;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Utils.States.EndGameState;
import it.polimi.ingsw.Utils.States.PickCardState;
import it.polimi.ingsw.Utils.States.TotemPlacingState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.*;

public class ControllerTest
{
	private Game game;
	private Controller controller;
    private GameFSM gameFSM;
    private GameEventBroker gameEventBroker;

	@BeforeEach
	void setup()
	{
		game=new Game();
        gameEventBroker = new GameEventBroker();
		controller=new Controller(game, gameEventBroker);
        gameFSM = new GameFSM(controller, gameEventBroker);
        controller.setGameFSM(gameFSM);
	}

	private void addPlayers(int n)
	{
		for(int i=0; i<n; i++)
			controller.addPlayer(new Player("P"+i, "Player"+i));
	}

	private void reachPhaseOne(int n)
	{
		for(int i=0; i<n; i++)
		{
			Player current=controller.getCurrentPlayer();
			controller.placeTotem(current, (char)('B' + i));
		}
        gameEventBroker.publish(new TakeCardsEvent("Test"));
	}


	@Test
	void testAddPlayer()
	{
		Player p=new Player("P1", "Player1");
		controller.addPlayer(p);

		assertEquals(1, game.getPlayers().size());
		assertTrue(game.getPlayers().contains(p));
	}

	@Test
	void addDuplicatePlayerTest()
	{
		Player p=new Player("P1", "Player1");
		controller.addPlayer(p);

		assertThrows(PlayerAlreadyInGameException.class, () -> controller.addPlayer(p));
	}

	@Test
	void addSixthPlayerTest()
	{
		addPlayers(5);

		assertThrows(InvalidPlayerCountException.class, () -> controller.addPlayer(new Player("P6", "Player6")));
	}

	@Test
	void addPlayerAfterGameStartTest()
	{
		controller.setMaxPlayers(2);

		addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

		assertThrows(InvalidGameStateException.class, () -> controller.addPlayer(new Player("Late", "Late")));
	}

	@Test
	void startGameTest()
	{

		controller.setMaxPlayers(2);
		addPlayers(2);
		gameEventBroker.publish(new StartGameEvent("test"));

		assert(gameFSM.getCurrentState().getClass().equals(TotemPlacingState.class));
	}

	@Test
	void startGameNoPlayerTest()
	{
		assertThrows(NotEnoughPlayersException.class, () -> gameEventBroker.publish(new StartGameEvent("test")));
	}

	@Test
	void startGameLessPlayerTest()
	{
		addPlayers(1);
		assertThrows(InvalidPlayerCountException.class, () -> gameEventBroker.publish(new StartGameEvent("test")));
	}

	@Test
	void startGameTwiceTest()
	{
		controller.setMaxPlayers(2);
		addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

		assertThrows(InvalidGameStateException.class, () -> controller.startGame());
	}

	@Test
	void nextRoundTest()
	{
		controller.setMaxPlayers(2);
		addPlayers(2);
		gameEventBroker.publish(new StartGameEvent("test"));
        gameEventBroker.publish(new TakeCardsEvent("test"));
        gameEventBroker.publish(new ResolveEvent("test"));

		assertEquals(2, game.getCurrentRound());
	}

	@Test
	void nextRoundBeforeStartTest()
	{
		addPlayers(2);


	}

	@Test
	void endGameTest()
	{
		controller.setMaxPlayers(2);
		addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));
        gameEventBroker.publish(new TakeCardsEvent("test"));
        game.setCurrentRound(10);
        gameEventBroker.publish(new ResolveEvent("test"));

        assert(gameFSM.getCurrentState().getClass().equals(EndGameState.class));
	}

	@Test
	void endGameBeforeStartTest()
	{
		controller.setMaxPlayers(2);
		addPlayers(2);

		assertThrows(InvalidGameStateException.class, () -> controller.endGame());
	}

	@Test
	void singleWinnerTest()
	{
		controller.setMaxPlayers(2);

		Player p1=new Player("P1", "P1");
		Player p2=new Player("P2", "P2");

		controller.addPlayer(p1);
		controller.addPlayer(p2);

		p1.addPrestige(10);
		p2.addPrestige(5);

        gameEventBroker.publish(new StartGameEvent("test"));
        gameEventBroker.publish(new TakeCardsEvent("test"));
        game.setCurrentRound(10);
        gameEventBroker.publish(new ResolveEvent("test"));

		List<Player> winners=controller.getWinners();
		assertEquals(1, winners.size());
		assertTrue(winners.contains(p1));
	}

	@Test
	void winnersWithTieTest()
	{
		controller.setMaxPlayers(2);

		Player p1=new Player("P1", "P1");
		Player p2=new Player("P2", "P2");

		controller.addPlayer(p1);
		controller.addPlayer(p2);

		p1.addPrestige(10);
		p1.addFood(10);
		p2.addPrestige(10);

        gameEventBroker.publish(new StartGameEvent("test"));
        gameEventBroker.publish(new TakeCardsEvent("test"));
        game.setCurrentRound(10);
        gameEventBroker.publish(new ResolveEvent("test"));

		List<Player> winners=controller.getWinners();
		assertEquals(1, winners.size());
		assertTrue(winners.contains(p1));
	}

	@Test
	void multipleWinnerTest()
	{
		controller.setMaxPlayers(3);

		Player p1=new Player("P1", "P1");
		Player p2=new Player("P2", "P2");
		Player p3=new Player("P3", "P3");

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

		List<Player> winners=controller.getWinners();
		assertFalse(winners.isEmpty());
		assertTrue(winners.contains(p1) && winners.contains(p3));
	}

	@Test
	void getWinnersBeforeGameEndTest()
	{
		controller.setMaxPlayers(2);

		Player p1=new Player("P1", "P1");
		Player p2=new Player("P2", "P2");

		controller.addPlayer(p1);
		controller.addPlayer(p2);

		p1.addPrestige(10);
		p2.addPrestige(5);

        gameEventBroker.publish(new StartGameEvent("test"));

		assertThrows(InvalidGameStateException.class, () -> controller.getWinners());
	}

	@Test
	void placeTotemTest()
	{
		controller.setMaxPlayers(2);

		addPlayers(2);
		gameEventBroker.publish(new StartGameEvent("test"));

		Player current=controller.getCurrentPlayer();
		controller.placeTotem(current, 'B');

		assertFalse(controller.getPlayerOrder().contains(current));
	}

	@Test
	void placeTotemOutOfRangeTest()
	{
		controller.setMaxPlayers(2);

		addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

		Player current=controller.getCurrentPlayer();
		assertThrows(IndexOutOfBoundsException.class, () -> controller.placeTotem(current, 'A'));
	}

	@Test
	void executeActionWrongPhase()
	{
		controller.setMaxPlayers(2);

		addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

		Player current=controller.getCurrentPlayer();

		assertThrows(InvalidGameStateException.class, () -> controller.takeCards(current, List.of()));
	}

	@Test
	void completeActionTest()
	{
		controller.setMaxPlayers(2);

		addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));
		reachPhaseOne(2);

		Player first=controller.getCurrentPlayer();
        gameEventBroker.publish(new TakeCardsEvent("test"));

		controller.takeCards(first, List.of());

		assertNotEquals(first, controller.getCurrentPlayer());
	}

	@Test
	void takeFromUpperTest()
	{
		controller.setMaxPlayers(2);

		addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

		Player player=controller.getCurrentPlayer();
		player.setFood(100);

        controller.placeTotem(player, 'B');

        player = controller.getCurrentPlayer();

        controller.placeTotem(player, 'C');

		String cardID=game.getBoard().getUpperRow().stream()
				.filter(c -> !c.isEvent())
				.map(Card::getId)
				.findFirst()
				.orElse(null);

        gameEventBroker.publish(new TakeCardsEvent("test"));

		player = controller.getCurrentPlayer();
		int tribeBefore=player.getTribe().getCards().size();

		controller.takeCards(player, List.of(cardID));

		assertEquals(tribeBefore+1, player.getTribe().getCards().size());
	}

	@Test
	void takeFromLowerTest()
	{
		controller.setMaxPlayers(2);

		addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

		Player player=controller.getCurrentPlayer();
		player.setFood(100);

        controller.placeTotem(player, 'B');

        player = controller.getCurrentPlayer();

        controller.placeTotem(player, 'C');

		String cardID=game.getBoard().getLowerRow().stream()
				.filter(c -> !c.isEvent())
				.map(Card::getId)
				.findFirst()
				.orElse(null);

		gameEventBroker.publish(new TakeCardsEvent("test"));

		player = controller.getCurrentPlayer();
		int tribeBefore=player.getTribe().getCards().size();

		controller.takeCards(player, List.of(cardID));

		assertEquals(tribeBefore+1, player.getTribe().getCards().size());
	}

	@Test
	void takeUnknownCardTest()
	{
		controller.setMaxPlayers(2);

		addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

		Player player=controller.getCurrentPlayer();
        gameEventBroker.publish(new TakeCardsEvent("test"));

		assertThrows(IllegalArgumentException.class, () -> controller.takeCards(player, List.of("CARD_0")));
	}

	@Test
	void takeEventCard()
	{
		controller.setMaxPlayers(2);

		addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

		Player player=controller.getCurrentPlayer();

		String cardID=game.getBoard().getUpperRow().stream()
				.filter(c -> c.isEvent())
				.map(Card::getId)
				.findFirst()
				.orElse(null);

        gameEventBroker.publish(new TakeCardsEvent("test"));

		assertThrows(InvalidCardSelectionException.class, () -> controller.takeCards(player, List.of(cardID)));
	}

    @Test
    void getDTOTest1()
	{
		controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));
        assertEquals(TotemPlacingState.class, gameFSM.getCurrentState().getClass());

        GameDTO dto =  controller.gameSnapshot();
        assertEquals("TotemPlacingState", dto.gameState());
    }


    @Test
    void getDTOTest2()
	{
		controller.setMaxPlayers(2);

        addPlayers(2);
        gameEventBroker.publish(new StartGameEvent("test"));

        reachPhaseOne(2);

        assertEquals(PickCardState.class, gameFSM.getCurrentState().getClass());

        GameDTO dto =  controller.gameSnapshot();
        assertEquals("PickCardState", dto.gameState());
    }

	@Test
	void turnOrderWithBuildingOnEndRoundEffectTest()
	{
		controller.setMaxPlayers(2);

		addPlayers(2);
		gameEventBroker.publish(new StartGameEvent("test"));

		reachPhaseOne(2);

		Player p=controller.getPlayers().getFirst();

		p.addToTribe(new BuildingCard(1, "", 0, 0, new onEndRoundEffect(new OfferCard(' ', 2, 0, 1, 0))));

		assertEquals(3, controller.getPlayerOrder().size(), "There must be 3 players in the turn order");
		assertEquals(p, controller.getPlayerOrder().getLast());
	}

	@Test
	void disconnectionTurnOrderTest()
	{
		controller.setMaxPlayers(3);

		addPlayers(3);
		gameEventBroker.publish(new StartGameEvent("test"));

		reachPhaseOne(3);

		List<Player> turnOrderBefore=controller.getPlayers();
		Player p=turnOrderBefore.getFirst();

		controller.disconnect(p);

		assertFalse("Player ", controller.getPlayerOrder().contains(p));
	}

	@Test
	void reconnectionTurnOrderTest1()
	{
		controller.setMaxPlayers(3);

		addPlayers(3);
		gameEventBroker.publish(new StartGameEvent("test"));

		reachPhaseOne(3);

		List<Player> turnOrderBefore=controller.getPlayerOrder();
		Player p=turnOrderBefore.getFirst();

		controller.disconnect(p);
		controller.reconnect(p);

		assertFalse("There must be 2 players in the turn order", controller.getPlayerOrder().equals(turnOrderBefore));
	}

	@Test
	void reconnectionTurnOrderTest2()
	{
		controller.setMaxPlayers(3);

		addPlayers(3);
		gameEventBroker.publish(new StartGameEvent("test"));

		reachPhaseOne(3);

		List<Player> turnOrderBefore=controller.getPlayerOrder();
		Player p0=turnOrderBefore.getFirst();
		Player p1=turnOrderBefore.get(1);
		Player p2=turnOrderBefore.get(2);

		controller.disconnect(p0);
		controller.reconnect(p0);

		List<Player> turnPostReconnection=controller.getPlayerOrder();

		assertEquals(p1, turnPostReconnection.get(0), "P1 must be the current player");
		assertEquals(p2, turnPostReconnection.get(1), "P2 must be the 2nd player");
		assertEquals(p0, turnPostReconnection.get(2), "P0 must be the last after reconnection");
	}
}
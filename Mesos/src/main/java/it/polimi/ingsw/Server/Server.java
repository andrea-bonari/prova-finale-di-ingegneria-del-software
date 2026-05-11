package it.polimi.ingsw.Server;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Exceptions.InvalidPlayerCountException;
import it.polimi.ingsw.Exceptions.PlayerAlreadyInGameException;
import it.polimi.ingsw.Model.Cards.BuildingCard;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Utils.DebugLog;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class Server
{
	private final Controller controller;
	private final Game game;

	//NETWORK
	private final ConcurrentHashMap<String, ConnectionInterface> playerLookup=new ConcurrentHashMap<>();
	private final ConcurrentHashMap<String, HeartbeatMonitor> heartbeatMonitor=new ConcurrentHashMap<>();

	public Server()
	{
		game=new Game();
		controller=new Controller(game);
		//TODO: DB setup and connection
	}

	public void start()
	{
		playerLogin();
		controller.startGame();

		broadcast(controller.gameSnapshot());

		while(!controller.isGameEnd())
		{
			switch(controller.getPhase())
			{
				case TOTEM_PLACING -> handleTotemPlacing();
				case PATH_RESOLVE -> handlePathResolve();
			}
		}

		broadcast(controller.getWinners());
	}

	public void playerLogin()
	{
		// TODO: loop per accesso client
	}

	private synchronized void registerPlayer(String playerID, String playerNickname, ConnectionInterface connection)
	{
		try
		{
			controller.addPlayer(new Player(playerID, playerNickname));
			playerLookup.put(playerID, connection);
			//TODO add player in DB
			connection.send("BENVENUTO: "+playerNickname);

			HeartbeatMonitor monitor=new HeartbeatMonitor(playerID, connection);
			heartbeatMonitor.put(playerID, monitor);
			monitor.start();

			DebugLog.log(DebugLog.LogLevel.INFO, "Added "+playerID+" to players list");
		}
		catch(InvalidPlayerCountException | PlayerAlreadyInGameException e)
		{
			connection.send(e.getMessage());
			DebugLog.log(DebugLog.LogLevel.ERROR, "exception: "+e.getMessage()+", to "+playerID);
		}
	}

	private void handleTotemPlacing()
	{
		DebugLog.log(DebugLog.LogLevel.INFO, "Start totem phase");
		List<Player> turnOrder=controller.getTurnOrder();

		for(Player p:turnOrder)
		{
			sendTo(p.getId(), new Request());

			List<String> response=receiveFrom(p.getId());
			controller.placeTotem(p, Integer.parseInt(response.getFirst()));

			broadcast(controller.gameSnapshot());
		}

		DebugLog.log(DebugLog.LogLevel.INFO, "End totem phase");
	}

	private void handlePathResolve()
	{
		DebugLog.log(DebugLog.LogLevel.INFO, "Start path phase");
		List<Player> turnOrder=controller.getTurnOrder();

		for(Player p:turnOrder)
		{
			sendTo(p.getId(), new Request(controller.executeActions(p)));

			List<String> response=receiveFrom(p.getId());
			controller.takeCards(p, response);
			controller.completeAction(p);

			broadcast(controller.gameSnapshot());
		}

		//building effect
		for(Player p: controller.getPlayers())
			for(BuildingCard b:p.getBuildings())
			{
				if(b.getEffect().onEndRound()==null) continue;

				sendTo(p.getId(), b.getEffect().onEndRound());

				List<String> response=receiveFrom(p.getId());
				controller.takeCards(p, response);

				broadcast(controller.gameSnapshot());

				break;
			}

		DebugLog.log(DebugLog.LogLevel.INFO, "End totem phase");
	}

	//MESSAGE SENDING
	//IDEA: using multi-thread for optimization?
	private void broadcast(Object message)
	{
		DebugLog.log(DebugLog.LogLevel.COMMUNICATION, "Sending broadcast to all users");
		playerLookup.values().forEach(conn -> conn.send(message));
	}

	private void sendTo(String playerID, Object message)
	{
		DebugLog.log(DebugLog.LogLevel.COMMUNICATION, "Sending "+message+" to "+playerID);
		playerLookup.get(playerID).send(message);
	}
}
package it.polimi.ingsw.Main;


import java.io.IOException;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.Handlers.GameEventBroker;
import it.polimi.ingsw.Events.Handlers.GameFSM;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Utils.DebugLog;

public class MainServer
{
	private static final int RMI_PORT=1099;
	private static final int SOCKET_PORT=56789;

	public static void main(String[] args) throws IOException
	{
		DebugLog.log(DebugLog.LogLevel.INFO, "Server starting...");

		Game game = new Game();
		GameEventBroker eventBroker = new GameEventBroker();
		Controller controller = new Controller(game, eventBroker);
		controller.setGameFSM(new GameFSM(controller, eventBroker));

		ConnectionManager connectionManager = ConnectionManager.create(SOCKET_PORT, RMI_PORT, controller);

		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			DebugLog.log(DebugLog.LogLevel.INFO, "Shutting down server...");
			try {
				connectionManager.close();
			} catch (Exception e) {
				DebugLog.log(DebugLog.LogLevel.ERROR, "Error while closing connection manager: " + e.getMessage());
			}
		}));

		DebugLog.log(DebugLog.LogLevel.INFO, "Server is ready. Waiting for connections");
	}
}
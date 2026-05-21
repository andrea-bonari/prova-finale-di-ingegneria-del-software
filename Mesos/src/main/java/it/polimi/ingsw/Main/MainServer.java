package it.polimi.ingsw.Main;

import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Utils.Logger;

import java.io.IOException;

public class MainServer
{
	private static final int RMI_PORT = 1099;
	private static final int SOCKET_PORT = 56789;

	public static void main(String[] args) throws IOException
	{
		Logger.info("Server starting...");

		ConnectionManager connectionManager = ConnectionManager.create(SOCKET_PORT, RMI_PORT);

		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			Logger.info("Shutting down server...");
			try {
				connectionManager.close();
			} catch (Exception e) {
				Logger.error("Error while closing connection manager: " + e.getMessage());
			}
		}));

		Logger.info("Server is ready. Waiting for connections");
	}
}
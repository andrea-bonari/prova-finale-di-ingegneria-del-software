package it.polimi.ingsw.Main;

import it.polimi.ingsw.Database.Database;
import it.polimi.ingsw.Exceptions.DatabaseConnectionFailureException;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Utils.Logger;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Main entry point for the Server application.<p>
 * This class is responsible for initialising the server environment, configuring the default network
 * ports for both RMI and Socket communication, and starting the centralized {@link ConnectionManager}.<p>
 * Before exposing any network listeners, the server explicitly test the connection to the database and
 * ensures the database schema is fully initialized. If the database is unreachable, a {@link DatabaseConnectionFailureException}
 * is caught and the startup sequence is aborted immediately.<p>
 * It also registers a JVM shutdown hook to ensure a graceful termination, guaranteeing that all
 * active network connections and bound registry resources are properly released when the server stops.
 */
public class MainServer
{
	private static final int RMI_PORT = 1099;
	private static final int SOCKET_PORT = 56789;

	public static void main(String[] args) throws IOException, SQLException
	{
		Logger.info("Server starting...");

		//Database
		try
		{
			Logger.info("Verifying database connectivity and initializing schema...");
			Database.getInstance().getConnection();
			Logger.info("Database validation successful.");
		}
		catch(DatabaseConnectionFailureException e)
		{
			Logger.error("Database initialization failed! Aborting server startup. Reason: "+e.getMessage());

			System.exit(1);
			return;
		}

		//Connection
		ConnectionManager connectionManager = ConnectionManager.create(SOCKET_PORT, RMI_PORT);

		//Shutdown hook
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
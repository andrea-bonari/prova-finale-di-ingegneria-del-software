package it.polimi.ingsw.main;

import it.polimi.ingsw.exceptions.DatabaseConnectionFailureException;
import it.polimi.ingsw.network.server.ConnectionManager;
import it.polimi.ingsw.utils.Database;
import it.polimi.ingsw.utils.Logger;

import java.io.IOException;
import java.net.ServerSocket;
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
public class MainServer {
    private static final int RMI_PORT = 1099;
    private static final int SOCKET_PORT = 56789;

    /**
     * The main method serves as the entry point for the Server application. It initializes the server environment,
     * configures the default network ports for both RMI and Socket communication, and starts the centralized {@link ConnectionManager}. It also validates the database connectivity and schema initialization before exposing any network listeners
     *
     * @param args the command-line arguments
     * @throws IOException  if an I/O error occurs
     * @throws SQLException if a database error occurs
     */
    public static void main(String[] args) throws IOException, SQLException {
        Logger.info("Server starting...");

        int rmiPort = RMI_PORT;
        int socketPort = SOCKET_PORT;

        if (args.length != 0) {
            try {
                for (int i = 0; i < args.length; i++) {
                    if (args[i].equals("--rmi") && i + 1 < args.length)
                        rmiPort = Integer.parseInt(args[++i]);
                    else if (args[i].equals("--socket") && i + 1 < args.length)
                        socketPort = Integer.parseInt(args[++i]);
                    else if (args[i].equals("-h") || args[i].equals("--help")) {
                        printHelp();
                        System.exit(0);
                    }
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid port value. Must be an integer.");
            }
        }

        if (!isPortAvailable(socketPort)) {
            Logger.error("Impossible starting server, socket port is already busy.");
            System.exit(1);
        }

        if (!isPortAvailable(rmiPort)) {
            Logger.error("Impossible starting server, RMI port is already busy.");
            System.exit(1);
        }

        //Database
        try {
            Logger.info("Verifying database connectivity and initializing schema...");
            Database.getInstance().getConnection();
            Logger.info("Database validation successful.");
        } catch (DatabaseConnectionFailureException e) {
            Logger.error("Database initialization failed! Aborting server startup. Reason: " + e.getMessage());

            System.exit(1);
            return;
        }

        try {
            //Connection
            ConnectionManager connectionManager = ConnectionManager.create(socketPort, rmiPort);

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
        } catch (IOException e) {
            Logger.error("Error during network services initialisation: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Prints the usage help message to the console, providing guidance on how to run the server application with the appropriate command-line arguments. It includes options for specifying custom ports for RMI and Socket communication, as well as a help flag for displaying this information.
     */
    private static void printHelp() {
        System.out.println("""
                Usage options:
                	--socket <port>
                	--rmi <port>
                	--help, -h
                
                Example (default):
                	java ServerMain --socket 56789 --rmi 1099
                """);
    }

    private static boolean isPortAvailable(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            serverSocket.setReuseAddress(true);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
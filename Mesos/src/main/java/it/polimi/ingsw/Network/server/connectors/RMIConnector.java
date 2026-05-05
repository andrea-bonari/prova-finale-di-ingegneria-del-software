package it.polimi.ingsw.Network.server.connectors;

import it.polimi.ingsw.Network.Controller;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Network.common.events.Event;
import it.polimi.ingsw.Network.server.RMIPacketWrapper;
import it.polimi.ingsw.Network.server.ConnectionManager;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

/**
 * Sets up the RMI registry and exposes a factory for creating remote sessions.
 */
public class RMIConnector implements AutoCloseable {
    /**
     * Remote factory interface for creating RMI sessions.
     */
    public interface RMIFactory extends Remote {
        /**
         * Creates a session for the given username.
         *
         * @param username client username
         * @param handler remote callback for server-to-client packets
         * @return a remote session or null when the request is rejected
         * @throws RemoteException when the remote call fails
         */
        Session createSession(String username, RMIPacketWrapper handler) throws RemoteException;
    }

    /**
     * RMI-backed session implementation that executes events on the controller.
     */
    private static class RMISessionImpl extends UnicastRemoteObject implements Session {
        private final Controller controller;
        private final ConnectionManager connectionManager;
        private final String username;

        /**
         * Creates and registers a new RMI session.
         *
         * @param controller game controller
         * @param connectionManager connection registry
         * @param username client username
         * @param handler remote callback for server-to-client packets
         * @throws RemoteException when RMI export fails
         */
        protected RMISessionImpl(Controller controller, ConnectionManager connectionManager, String username, RMIPacketWrapper handler) throws RemoteException {
            this.controller = controller;
            this.connectionManager = connectionManager;
            this.username = username;
            connectionManager.registerPlayer(username, packet -> {
                try {
                    handler.handlePacket(packet);
                } catch (RemoteException _) { }
            });
        }

        /**
         * Executes an event on the controller with the session identity.
         *
         * @param event event to execute
         * @throws RemoteException when the remote call fails
         */
        @Override
        public void sendEvent(Event event) throws RemoteException {
            synchronized (controller) {
                event.execute(controller, connectionManager, username);
            }
        }

        /**
         * Removes the session from the connection registry.
         *
         * @throws RemoteException when the remote call fails
         */
        @Override
        public void disconnect() throws RemoteException {
            connectionManager.removePlayer(username);
        }

        /**
         * Checks if the session is still registered.
         *
         * @return true if connected, false otherwise
         * @throws RemoteException when the remote call fails
         */
        @Override
        public Boolean isConnected() throws RemoteException {
            return connectionManager.hasPlayer(username);
        }

        /**
         * Returns the session username.
         *
         * @return username
         * @throws RemoteException when the remote call fails
         */
        @Override
        public String getUsername() throws RemoteException {
            return username;
        }
    }

    /**
     * Factory implementation bound into the RMI registry.
     */
    private static class RMIFactoryImpl extends UnicastRemoteObject implements RMIFactory {
        private final Controller controller;
        private final ConnectionManager connectionManager;

        /**
         * Creates the factory with access to the controller and connections.
         *
         * @param controller game controller
         * @param connectionManager connection registry
         * @throws RemoteException when RMI export fails
         */
        protected RMIFactoryImpl(Controller controller, ConnectionManager connectionManager) throws RemoteException {
            this.controller = controller;
            this.connectionManager = connectionManager;
        }

        /**
         * Creates a new session if the username is valid and free.
         *
         * @param username client username
         * @param handler remote callback for server-to-client packets
         * @return a session or null if the username is invalid or in use
         * @throws RemoteException when the remote call fails
         */
        @Override
        public Session createSession(String username, RMIPacketWrapper handler) throws RemoteException {
            if (username == null || username.isBlank() || connectionManager.hasPlayer(username)) {
                return null;
            }

            return new RMISessionImpl(controller, connectionManager, username, handler);
        }
    }

    private final Registry registry;
    private final RMIFactory factory;

    /**
     * Creates the registry and binds the session factory.
     *
     * @param port registry port
     * @param connectionManager connection registry
     * @param controller game controller used by events
     * @throws RemoteException when the registry or binding fails
     */
    public RMIConnector(int port, ConnectionManager connectionManager, Controller controller) throws RemoteException {
        registry = LocateRegistry.createRegistry(port);

        factory = new RMIFactoryImpl(controller, connectionManager);
        registry.rebind("RMIFactory", factory);
    }

    /**
     * Unbinds the factory from the registry.
     */
    public void close() throws Exception {
        try {
            UnicastRemoteObject.unexportObject(factory, true);
        } catch (java.rmi.NoSuchObjectException ignored) {
        }

        try {
            UnicastRemoteObject.unexportObject(registry, true);
        } catch (java.rmi.NoSuchObjectException ignored) {
        }
    }
}
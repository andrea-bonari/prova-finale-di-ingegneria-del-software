package it.polimi.ingsw.Network.server.connectors;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Network.common.events.PingEvent;
import it.polimi.ingsw.Network.common.events.PlaceTotemEvent;
import it.polimi.ingsw.Network.common.events.ReadyEvent;
import it.polimi.ingsw.Network.common.events.StartGameEvent;
import it.polimi.ingsw.Network.common.events.TakeCardEvent;
import it.polimi.ingsw.Network.common.packets.LobbyPacket;
import it.polimi.ingsw.Network.server.RMIPacketWrapper;
import it.polimi.ingsw.Network.server.ConnectionManager;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Set;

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
         * Removes the session from the connection registry.
         *
         * @throws RemoteException when the remote call fails
         */
        @Override
        public void disconnect() throws RemoteException {
            connectionManager.removePlayer(username);
            try {
                synchronized (controller) {
                    if (controller.removePlayer(username)) {
                        connectionManager.broadcast(new LobbyPacket(controller.lobbySnapshot()));
                    }
                }
            } catch (Exception _) { }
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

        @Override
        public void sendPing() throws RemoteException {
            synchronized (controller) {
                new PingEvent().execute(controller, connectionManager, username);
            }
        }

        @Override
        public void placeTotem(int pos) throws RemoteException {
            synchronized (controller) {
                new PlaceTotemEvent(pos).execute(controller, connectionManager, username);
            }
        }

        @Override
        public void takeCard(Set<String> cardIds) throws RemoteException {
            synchronized (controller) {
                new TakeCardEvent(cardIds).execute(controller, connectionManager, username);
            }
        }

        @Override
        public void setReady(boolean ready) throws RemoteException {
            synchronized (controller) {
                new ReadyEvent(ready).execute(controller, connectionManager, username);
            }
        }

        @Override
        public void startGame() throws RemoteException {
            synchronized (controller) {
                new StartGameEvent().execute(controller, connectionManager, username);
            }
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

            try {
                synchronized (controller) {
                    controller.addPlayer(new it.polimi.ingsw.Model.Player(username, username));
                }
            } catch (Exception _) {
                return null;
            }

            Session session = new RMISessionImpl(controller, connectionManager, username, handler);
            try {
                connectionManager.broadcast(new it.polimi.ingsw.Network.common.packets.LobbyPacket(controller.lobbySnapshot()));
            } catch (Exception _) { }

            return session;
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
        } catch (java.rmi.NoSuchObjectException _) {
        }

        try {
            UnicastRemoteObject.unexportObject(registry, true);
        } catch (java.rmi.NoSuchObjectException _) {
        }
    }
}
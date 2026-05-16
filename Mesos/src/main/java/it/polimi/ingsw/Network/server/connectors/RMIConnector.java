package it.polimi.ingsw.Network.server.connectors;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Network.common.events.*;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.RMIPacketWrapper;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Set;
import java.util.UUID;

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
         * @param handler remote callback for server-to-client packets
         * @return a remote session or null when the request is rejected
         * @throws RemoteException when the remote call fails
         */
        Session createSession(RMIPacketWrapper handler) throws RemoteException;
    }

    /**
     * RMI-backed session implementation that executes events on the controller.
     */
    private static class RMISessionImpl extends UnicastRemoteObject implements Session {
        private final ConnectionManager connectionManager;

        public UUID uuid;

        /**
         * Creates and registers a new RMI session.
         *
         * @param controller game controller
         * @param connectionManager connection registry
         * @param username client username
         * @param handler remote callback for server-to-client packets
         * @throws RemoteException when RMI export fails
         */
        protected RMISessionImpl(ConnectionManager connectionManager, RMIPacketWrapper handler) throws RemoteException {
            this.connectionManager = connectionManager;
            this.uuid = connectionManager.registerNewPlayer(packet -> {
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
            connectionManager.removePlayer(uuid);
        }

        /**
         * Checks if the session is still registered.
         *
         * @return true if connected, false otherwise
         * @throws RemoteException when the remote call fails
         */
        @Override
        public Boolean isConnected() throws RemoteException {
            return connectionManager.hasPlayer(uuid);
        }

        @Override
        public void sendPing() throws RemoteException {
            connectionManager.handleEvent(uuid, new PingEvent());
        }

        @Override
        public void placeTotem(int pos) throws RemoteException {
            connectionManager.handleEvent(uuid, new PlaceTotemEvent(pos));
        }

        @Override
        public void takeCard(Set<String> cardIds) throws RemoteException {
            connectionManager.handleEvent(uuid, new TakeCardEvent(cardIds));
        }

        @Override
        public void setUsername(String username) throws RemoteException {
            connectionManager.handleEvent(uuid, new SendUsernameEvent(username));
        }

        @Override
        public void setLobby(String lobbyId) throws RemoteException {
            connectionManager.handleEvent(uuid, new SelectLobbyEvent(lobbyId));
        }
    }

    /**
     * Factory implementation bound into the RMI registry.
     */
    private static class RMIFactoryImpl extends UnicastRemoteObject implements RMIFactory {
        private final ConnectionManager connectionManager;

        /**
         * Creates the factory with access to the controller and connections.
         *
         * @param controller game controller
         * @param connectionManager connection registry
         * @throws RemoteException when RMI export fails
         */
        protected RMIFactoryImpl(ConnectionManager connectionManager) throws RemoteException {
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
        public Session createSession(RMIPacketWrapper handler) throws RemoteException {
            Session session = new RMISessionImpl(connectionManager, handler);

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
    public RMIConnector(int port, ConnectionManager connectionManager) throws RemoteException {
        registry = LocateRegistry.createRegistry(port);

        factory = new RMIFactoryImpl(connectionManager);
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
package it.polimi.ingsw.network.server.connectors;

import it.polimi.ingsw.network.client.Session;
import it.polimi.ingsw.network.common.events.*;
import it.polimi.ingsw.network.server.ConnectionManager;
import it.polimi.ingsw.network.server.RMIPacketWrapper;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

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
        private final Set<RMISessionImpl> sessions;

        public UUID uuid;

        /**
         * Creates and registers a new RMI session.
         *
         * @param connectionManager connection registry
         * @param handler           remote callback for server-to-client packets
         * @throws RemoteException when RMI export fails
         */
        protected RMISessionImpl(ConnectionManager connectionManager, RMIPacketWrapper handler, Set<RMISessionImpl> sessions, int rmiPort) throws RemoteException {
            super(rmiPort);
            this.connectionManager = connectionManager;
            this.sessions = sessions;
            this.uuid = UUID.randomUUID();
            connectionManager.registerNewPlayer(uuid, packet -> {
                try {
                    handler.handlePacket(packet);
                } catch (RemoteException _) {
                }
            });
        }

        /**
         * Removes the session from the connection registry.
         *
         * @throws RemoteException when the remote call fails
         */
        @Override
        public void disconnect() throws RemoteException {
            sessions.remove(this);
            try {
                UnicastRemoteObject.unexportObject(this, true);
            } catch (java.rmi.NoSuchObjectException _) {
            }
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

        /**
         * Sends a ping event to the server to test the connection.
         */
        @Override
        public void sendPing() throws RemoteException {
            connectionManager.handleEvent(uuid, new PingEvent());
        }

        /**
         * Sends a request to the server to place a totem on the specified path card.
         */
        @Override
        public void placeTotem(char pos) throws RemoteException {
            connectionManager.handleEvent(uuid, new PlaceTotemEvent(pos));
        }

        /**
         * Sends a request to the server to take the specified cards.
         */
        @Override
        public void takeCard(List<String> cardIds) throws RemoteException {
            connectionManager.handleEvent(uuid, new TakeCardEvent(cardIds));
        }

        /**
         * Sets the username for the session.
         *
         * @param username the username to set
         * @throws RemoteException when the remote call fails
         */
        @Override
        public void setUsername(String username) throws RemoteException {
            connectionManager.handleEvent(uuid, new SendUsernameEvent(username));
        }

        /**
         * Sets the lobby for the session.
         *
         * @param lobbyId    the ID of the lobby to join
         * @param maxPlayers the maximum number of players in the lobby
         * @throws RemoteException when the remote call fails
         */
        @Override
        public void setLobby(String lobbyId, int maxPlayers) throws RemoteException {
            connectionManager.handleEvent(uuid, new SelectLobbyEvent(lobbyId, maxPlayers));
        }

        /**
         * Requests the list of available lobbies from the server.
         *
         * @throws RemoteException when the remote call fails
         */
        @Override
        public void requestLobbyList() throws RemoteException {
            connectionManager.handleEvent(uuid, new RequestLobbyListEvent());
        }
    }

    /**
     * Factory implementation bound into the RMI registry.
     */
    private static class RMIFactoryImpl extends UnicastRemoteObject implements RMIFactory {
        private final ConnectionManager connectionManager;
        private final Set<RMISessionImpl> sessions;
        private final int rmiPort;

        /**
         * Creates the factory with access to the controller and connections.
         *
         * @param connectionManager connection registry
         * @throws RemoteException when RMI export fails
         */
        protected RMIFactoryImpl(ConnectionManager connectionManager, Set<RMISessionImpl> sessions, int rmiPort) throws RemoteException {
            this.connectionManager = connectionManager;
            this.sessions = sessions;
            this.rmiPort = rmiPort;
        }

        /**
         * Creates a new session if the username is valid and free.
         *
         * @param handler remote callback for server-to-client packets
         * @return a session or null if the username is invalid or in use
         * @throws RemoteException when the remote call fails
         */
        @Override
        public Session createSession(RMIPacketWrapper handler) throws RemoteException {
            Session session = new RMISessionImpl(connectionManager, handler, sessions, rmiPort);
            sessions.add((RMISessionImpl) session);

            return session;
        }
    }

    private final Registry registry;
    private final RMIFactory factory;
    private final Set<RMISessionImpl> sessions = ConcurrentHashMap.newKeySet();

    /**
     * Creates the registry and binds the session factory.
     *
     * @param port              registry port
     * @param connectionManager connection registry
     * @throws RemoteException when the registry or binding fails
     */
    public RMIConnector(int port, ConnectionManager connectionManager) throws RemoteException {
        registry = LocateRegistry.createRegistry(port);

        factory = new RMIFactoryImpl(connectionManager, sessions, port);
        registry.rebind("RMIFactory", factory);
    }

    /**
     * Unbinds the factory from the registry.
     */
    public void close() {
        for (RMISessionImpl session : sessions) {
            try {
                UnicastRemoteObject.unexportObject(session, true);
            } catch (java.rmi.NoSuchObjectException _) {
            }
        }
        sessions.clear();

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
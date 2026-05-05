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

public class RMIConnector {
    public interface RMIFactory extends Remote {
        Session createSession(String username, RMIPacketWrapper handler) throws RemoteException;
    }

    private static class RMISessionImpl extends UnicastRemoteObject implements Session {
        private final Controller controller;
        private final ConnectionManager connectionManager;
        private final String username;

        protected RMISessionImpl(Controller controller, ConnectionManager connectionManager, String username, RMIPacketWrapper handler) throws RemoteException {
            this.controller = controller;
            this.connectionManager = connectionManager;
            this.username = username;
            connectionManager.registerPlayer(username, packet -> {
                try {
                    handler.handlePacket(packet);
                } catch (RemoteException e) { }
            });
        }

        @Override
        public void sendEvent(Event event) throws RemoteException {
            synchronized (controller) {
                event.execute(controller, connectionManager, username);
            }
        }

        @Override
        public void disconnect() throws RemoteException {
            connectionManager.removePlayer(username);
        }

        @Override
        public Boolean isConnected() throws RemoteException {
            return connectionManager.hasPlayer(username);
        }

        @Override
        public String getUsername() throws RemoteException {
            return username;
        }
    }

    private static class RMIFactoryImpl extends UnicastRemoteObject implements RMIFactory {
        private final Controller controller;
        private final ConnectionManager connectionManager;

        protected RMIFactoryImpl(Controller controller, ConnectionManager connectionManager) throws RemoteException {
            this.controller = controller;
            this.connectionManager = connectionManager;
        }

        @Override
        public Session createSession(String username, RMIPacketWrapper handler) throws RemoteException {
            if (username == null || username.isBlank() || connectionManager.hasPlayer(username)) {
                return null;
            }

            return new RMISessionImpl(controller, connectionManager, username, handler);
        }
    }

    private final Registry registry;

    public RMIConnector(int port, ConnectionManager connectionManager, Controller controller) throws RemoteException {
        registry = LocateRegistry.createRegistry(port);

        RMIFactory factory = new RMIFactoryImpl(controller, connectionManager);
        registry.rebind("RMIFactory", factory);
    }

    public void close() {
        try {
            registry.unbind("RMIFactory");
        } catch (Exception ignored) {}
    }
}
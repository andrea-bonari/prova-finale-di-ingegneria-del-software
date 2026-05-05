package it.polimi.ingsw.Network.client;

import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.connectors.RMIConnector;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.function.Consumer;

/**
 * Factory helpers for creating client sessions via Socket or RMI.
 */
public class SessionFactory {
    /**
     * Creates a socket-based session and validates the handshake.
     *
     * @param ip server address
     * @param port server port
     * @param username client username
     * @param callback handler invoked for each incoming packet
     * @return a connected session or null if handshake fails
     * @throws Exception if the socket connection fails
     */
    public static Session createSocketSession(String ip, int port, String username, Consumer<Packet> callback) throws Exception {
        SocketSession session = new SocketSession(ip, port, username, callback);

        if(session.isConnected()) {
            return session;
        } else {
            return null;
        }
    }

    /**
     * Creates an RMI-based session through the remote factory.
     *
     * @param ip registry address
     * @param port registry port
     * @param username client username
     * @param callback handler invoked for each incoming packet
     * @return a session proxy, or null if creation is refused by the server
     * @throws RemoteException when the registry or remote call fails
     * @throws NotBoundException when the factory is not bound in the registry
     */
    public static Session createRMISession(String ip, int port, String username, Consumer<Packet> callback) throws RemoteException, NotBoundException {
        Registry registry = LocateRegistry.getRegistry(ip, port);
        RMIConnector.RMIFactory factory = (RMIConnector.RMIFactory) registry.lookup("RMIFactory");
        return factory.createSession(username, new RMIPacketWrapperImpl(callback));
    }
}

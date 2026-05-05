package it.polimi.ingsw.Network.client;

import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.connectors.RMIConnector;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.function.Consumer;

public class SessionFactory {
    public static Session createSocketSession(String ip, int port, String username, Consumer<Packet> callback) throws Exception {
        SocketSession session = new SocketSession(ip, port, username, callback);

        if(session.isConnected()) {
            return session;
        } else {
            return null;
        }
    }

    public static Session createRMISession(String ip, int port, String username, Consumer<Packet> callback) throws RemoteException, NotBoundException {
        Registry registry = LocateRegistry.getRegistry(ip, port);
        RMIConnector.RMIFactory factory = (RMIConnector.RMIFactory) registry.lookup("RMIFactory");
        return factory.createSession(username, new RMIPacketWrapperImpl(callback));
    }
}

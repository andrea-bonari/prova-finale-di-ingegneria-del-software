package it.polimi.ingsw.Network.server;

import it.polimi.ingsw.Network.Controller;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.connectors.RMIConnector;
import it.polimi.ingsw.Network.server.connectors.SocketConnector;

import java.io.IOException;
import java.util.HashMap;
import java.util.function.Consumer;

public class ConnectionManager {
    private HashMap<String, Consumer<Packet>> handlers = new HashMap<>();
    private final SocketConnector socketConnector;
    private final RMIConnector rmiConnector;

    public ConnectionManager(int socketPort, int rmiPort, Controller controller) throws IOException {
        socketConnector = new SocketConnector(socketPort, this, controller);
        rmiConnector = new RMIConnector(rmiPort, this, controller);
        socketConnector.start();
    }

    public synchronized boolean hasPlayer(String username) {
        return handlers.containsKey(username);
    }

    public synchronized void registerPlayer(String username, Consumer<Packet> handler) {
        if(!hasPlayer(username))
            handlers.put(username, handler);
    }

    public synchronized void removePlayer(String username) {
        handlers.remove(username);
    }

    public synchronized void sendToPlayer(String username, Packet packet) {
        Consumer<Packet> sendHandle = handlers.get(username);
        if(sendHandle != null) sendHandle.accept(packet);
    }

    public synchronized void broadcast(Packet packet) {
        handlers.values().forEach(handler -> handler.accept(packet));
    }

    public void shutdown() {

    }
}

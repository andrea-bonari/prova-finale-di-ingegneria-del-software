package it.polimi.ingsw.Network.server;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.connectors.RMIConnector;
import it.polimi.ingsw.Network.server.connectors.SocketConnector;
import it.polimi.ingsw.Utils.Logger;

import java.io.IOException;
import java.net.Inet4Address;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Tracks active players and provides message routing utilities for the server.
 */
public class ConnectionManager {
    private HashMap<String, Consumer<Packet>> handlers = new HashMap<>();
    private final SocketConnector socketConnector;
    private final RMIConnector rmiConnector;
    private final ExecutorService threadPoolExecutor = Executors.newCachedThreadPool();

    /**
     * Starts socket and RMI connectors and prepares the routing table.
     *
     * @param socketPort TCP port for socket connections
     * @param rmiPort RMI registry port
     * @param controller game controller used by events
     * @throws IOException when socket binding fails
     */
    private ConnectionManager(int socketPort, int rmiPort, Controller controller) throws IOException {
        socketConnector = new SocketConnector(socketPort, this, controller);
        rmiConnector = new RMIConnector(rmiPort, this, controller);
        socketConnector.start();

		Logger.info("Server is running on ip:"+Inet4Address.getLocalHost().getHostAddress()+", socket port:"+socketPort+", RMI port:"+rmiPort);
    }

    /**
     * Checks whether a player is currently registered.
     *
     * @param username player username
     * @return true if present, false otherwise
     */
    public synchronized boolean hasPlayer(String username) {
        return handlers.containsKey(username);
    }

    /**
     * Registers a player and its packet send handler.
     *
     * @param username player username
     * @param handler consumer that sends packets to the player
     */
    public synchronized void registerPlayer(String username, Consumer<Packet> handler) {
        if(!hasPlayer(username)) {
            Logger.info("Registering player: " + username);
            handlers.put(username, handler);
        } else {
            Logger.warn("Attempted to register already registered player: " + username);
        }
    }

    /**
     * Removes a player from the routing table.
     *
     * @param username player username
     */
    public synchronized void removePlayer(String username) {
        handlers.remove(username);
        Logger.info("Removed player: " + username);
    }

    /**
     * Sends a packet to a specific player if registered.
     *
     * @param username target username
     * @param packet packet to send
     */
    public synchronized void sendToPlayer(String username, Packet packet) {
        Logger.debug("Sending packet to " + username + ": " + packet.getClass().getSimpleName());
        Consumer<Packet> sendHandle = handlers.get(username);
        if(sendHandle != null) sendHandle.accept(packet);
    }

    public void sendToPlayer(Player player, Packet packet) {
        sendToPlayer(player.getNickname(), packet);
    }

    /**
     * Broadcasts a packet to all connected players.
     *
     * @param packet packet to broadcast
     */
    public synchronized void broadcast(Packet packet) {
        Logger.debug("Broadcasting packet: " + packet.getClass().getSimpleName());
        
        handlers.values().parallelStream().forEach(
            handler -> threadPoolExecutor.submit(
                () -> handler.accept(packet)
            )
        );
    }

    /**
     * Closes network connectors and releases resources.
     */
    public synchronized void close() throws Exception {
        Logger.info("Shutting down ConnectionManager...");
        rmiConnector.close();
        socketConnector.close();
        handlers.clear();
    }

    /**
     * Singleton pattern: creates or retrieves the single instance of ConnectionManager.
     */
    private static ConnectionManager instance;

    /**
     * Initializes the ConnectionManager with specified ports and controller, starting network services.
     * 
     * @param socketPort
     * @param rmiPort
     * @param controller
     * @return
     * @throws IOException
     */
    public static ConnectionManager create(int socketPort, int rmiPort, Controller controller) throws IOException {
        instance = new ConnectionManager(socketPort, rmiPort, controller);
        return instance;
    }

    /**
     * Retrieves the singleton instance of ConnectionManager.
     * @return
     */
    public static ConnectionManager getInstance() {
        return instance;
    }
}

package it.polimi.ingsw.network.server.lobby;

import it.polimi.ingsw.network.common.events.Event;
import it.polimi.ingsw.network.common.events.Event.EventSender;
import it.polimi.ingsw.network.common.packets.Packet;
import it.polimi.ingsw.network.server.ConnectionManager;
import it.polimi.ingsw.utils.Logger;

import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Represents a lobby in the server where players can join, communicate, and participate in a game. The Lobby class manages player connections, event handling, and packet broadcasting within the lobby context. It provides methods for registering players, sending packets to specific players, broadcasting packets to all players, and handling events sent by players. The Lobby class also maintains a thread pool for executing tasks related to packet handling and event processing.
 */
public class Lobby implements AutoCloseable {
    private final String lobbyId;
    private final HashMap<String, Consumer<Packet>> handlers = new HashMap<>();
    private final ExecutorService threadPoolExecutor = Executors.newCachedThreadPool();
    protected final ConnectionManager connectionManager;

    /**
     * Constructs a new Lobby with the specified lobby identifier and connection manager. The lobbyId uniquely identifies the lobby, and the connectionManager is used for managing player connections and interactions within the lobby.
     *
     * @param lobbyId           the unique identifier for the lobby
     * @param connectionManager the connection manager responsible for managing player connections and interactions
     */
    public Lobby(String lobbyId, ConnectionManager connectionManager) {
        this.lobbyId = lobbyId;
        this.connectionManager = connectionManager;
    }

    /**
     * Returns the unique identifier of the lobby.
     *
     * @return the lobby identifier as a String
     */
    public String getLobbyId() {
        return lobbyId;
    }

    /**
     * Registers a player in the lobby with the specified username and send handler.
     *
     * @param username    the username of the player to register
     * @param sendHandler the handler for sending packets to the player
     * @throws IllegalStateException if the player is already registered
     */
    public synchronized void registerPlayer(String username, Consumer<Packet> sendHandler) throws IllegalStateException {
        handlers.put(username, sendHandler);
    }

    /**
     * Broadcasts a packet to all players in the lobby.
     *
     * @param packet the packet to broadcast
     */
    public synchronized void broadcast(Packet packet) {
        Logger.debug("Broadcasting packet to lobby " + lobbyId + ": " + packet.getClass().getSimpleName());

        handlers.values().parallelStream().forEach(
                handler -> threadPoolExecutor.submit(() -> handler.accept(packet))
        );
    }

    /**
     * Sends a packet to a specific player in the lobby.
     *
     * @param username the username of the player to send the packet to
     * @param packet   the packet to send
     */
    public synchronized void sendToPlayer(String username, Packet packet) {
        Consumer<Packet> handler = handlers.get(username);

        if (handler != null) {
            threadPoolExecutor.submit(() -> handler.accept(packet));
        } else {
            Logger.warn("Attempted to send packet to non-existent player: " + username);
        }
    }

    /**
     * Handles an event for a specific player in the lobby.
     *
     * @param username the username of the player triggering the event
     * @param event    the event to handle
     * @param playerId the ID of the player triggering the event
     */
    public void handleEvent(String username, Event event, UUID playerId) {
        event.execute(connectionManager, this, new EventSender(playerId, username));
    }

    /**
     * Returns the send handler for a specific player in the lobby.
     *
     * @param username the username of the player
     * @return the send handler for the player, or null if not found
     */
    public Consumer<Packet> getSendHandler(String username) {
        return handlers.get(username);
    }

    /**
     * Removes a player from the lobby.
     *
     * @param username the username of the player to remove
     */
    public void removePlayer(String username) {
        handlers.remove(username);
    }

    /**
     * Returns the number of players currently in the lobby.
     *
     * @return the number of players in the lobby
     */
    public int getPlayerCount() {
        return handlers.size();
    }

    /**
     * Closes the lobby and shuts down the thread pool executor.
     *
     * @throws Exception if an error occurs while closing the lobby
     */
    @Override
    public void close() throws Exception {
        threadPoolExecutor.shutdown();
    }

    /**
     * Checks if a player with the specified username is present in the lobby.
     *
     * @param username the username of the player to check
     * @return true if the player is present, false otherwise
     */
    public synchronized boolean hasPlayer(String username) {
        return handlers.containsKey(username);
    }

    /**
     * Casts this Lobby instance to a GameLobby. If the lobby is not a GameLobby, it throws an IllegalStateException.
     *
     * @return the GameLobby instance
     * @throws IllegalStateException if the lobby is not a GameLobby
     */
    public GameLobby asGameLobby() {
        if (!(this instanceof GameLobby)) {
            throw new IllegalStateException("Lobby is not a GameLobby");
        }

        return (GameLobby) this;
    }
}

package it.polimi.ingsw.Network.server.Lobby;

import it.polimi.ingsw.Network.common.events.Event;
import it.polimi.ingsw.Network.common.events.Event.EventSender;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Utils.Logger;

import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class Lobby implements AutoCloseable {
    private final String lobbyId;
    private final HashMap<String, Consumer<Packet>> handlers = new HashMap<>();
    private final ExecutorService threadPoolExecutor = Executors.newCachedThreadPool();
    protected final ConnectionManager connectionManager;

    public Lobby(String lobbyId, ConnectionManager connectionManager) {
        this.lobbyId = lobbyId;
        this.connectionManager = connectionManager;
    }

    public String getLobbyId() {
        return lobbyId;
    }

    public synchronized void registerPlayer(String username, Consumer<Packet> sendHandler) throws IllegalStateException {
        handlers.put(username, sendHandler);
    }

    public synchronized void broadcast(Packet packet) {
        Logger.debug("Broadcasting packet to lobby " + lobbyId + ": " + packet.getClass().getSimpleName());
        
        handlers.values().parallelStream().forEach(
            handler -> threadPoolExecutor.submit(() -> handler.accept(packet))
        );
    }

    public synchronized void sendToPlayer(String username, Packet packet) {
        Consumer<Packet> handler = handlers.get(username);

        if(handler != null) {
            threadPoolExecutor.submit(() -> handler.accept(packet));
        } else {
            Logger.warn("Attempted to send packet to non-existent player: " + username);
        }
    }

    public void handleEvent(String username, Event event, UUID playerId) {
        event.execute(connectionManager, this, new EventSender(playerId, username));
    }

    public Consumer<Packet> getSendHandler(String username) {
        return handlers.get(username);
    }

    public void removePlayer(String username) {
        handlers.remove(username);
    }

    public int getPlayerCount() {
        return handlers.size();
    }

    @Override
    public void close() throws Exception {
        threadPoolExecutor.shutdownNow();
    }

    public GameLobby asGameLobby() {
        if (!(this instanceof GameLobby)) {
            throw new IllegalStateException("Lobby is not a GameLobby");
        }

        return (GameLobby) this;
    }

    public synchronized boolean hasPlayer(String username) {
        return handlers.containsKey(username);
    }
}

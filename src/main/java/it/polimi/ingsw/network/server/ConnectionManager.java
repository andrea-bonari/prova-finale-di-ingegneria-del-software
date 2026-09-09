package it.polimi.ingsw.network.server;

import it.polimi.ingsw.dtos.LobbyStatusDTO;
import it.polimi.ingsw.network.common.events.Event;
import it.polimi.ingsw.network.common.packets.InitLobbyPacket;
import it.polimi.ingsw.network.common.packets.Packet;
import it.polimi.ingsw.network.server.lobby.GameLobby;
import it.polimi.ingsw.network.server.lobby.Lobby;
import it.polimi.ingsw.network.server.connectors.RMIConnector;
import it.polimi.ingsw.network.server.connectors.SocketConnector;
import it.polimi.ingsw.utils.Logger;
import javafx.util.Pair;

import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;

/**
 * Tracks active players and provides message routing utilities for the server.
 */
public class ConnectionManager {
    private final Lobby tempLobby = new Lobby(null, this);
    private final HashMap<String, GameLobby> lobbyMap = new HashMap<>();
    private final HashMap<UUID, Pair<String, String>> handlers = new HashMap<>(); //<UUID, <Lobby, Player>>
    private final SocketConnector socketConnector;
    private final RMIConnector rmiConnector;
    private final HashMap<UUID, Timer> disconnectionTimers = new HashMap<>();
    private final int DISCONNECTION_TIMER = 15000;

    /**
     * Starts socket and RMI connectors and prepares the routing table.
     *
     * @param socketPort TCP port for socket connections
     * @param rmiPort    RMI registry port
     * @throws IOException when socket binding fails
     */
    private ConnectionManager(int socketPort, int rmiPort) throws IOException {
        socketConnector = new SocketConnector(socketPort, this);
        rmiConnector = new RMIConnector(rmiPort, this);
        socketConnector.start();

        Logger.info("Server is running on ip: " + GetLocalIP.getLocalIP() + ", socket port: " + socketPort + ", RMI port: " + rmiPort);
    }

    /**
     * Refreshes the connection status for a player with the specified UUID.
     *
     * @param netUUID the UUID of the player whose connection status to refresh
     */
    public synchronized void refreshPlayerConnection(UUID netUUID) {
        Timer timer = disconnectionTimers.get(netUUID);
        if (timer != null) {
            timer.cancel();
        }

        Timer newTimer = new Timer();
        newTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                synchronized (ConnectionManager.this) {
                    String username = getUsername(netUUID);
                    Pair<String, String> info = handlers.get(netUUID);

                    if (info != null && info.getKey() != null && username != null) {
                        GameLobby lobby = getGameLobby(info.getKey());

                        if (lobby != null) {
                            lobby.handleDisconnection(username);
                            Logger.warn("Player with UUID " + netUUID + " disconnected due to timeout.");
                        }
                    }

                    removePlayer(netUUID);
                }
            }
        }, DISCONNECTION_TIMER);

        disconnectionTimers.put(netUUID, newTimer);
    }

    /**
     * Registers a new player with the specified UUID and send handler.
     *
     * @param netUUID     the UUID of the new player
     * @param sendHandler the handler for sending packets to the player
     */
    public synchronized void registerNewPlayer(UUID netUUID, Consumer<Packet> sendHandler) {
        tempLobby.registerPlayer(netUUID.toString(), sendHandler);
        handlers.put(netUUID, new Pair<>(null, null));
        refreshPlayerConnection(netUUID);

        Logger.info("New connection registered with UUID: " + netUUID);
    }

    /**
     * Adds a player to a lobby, creating the lobby if it does not exist.
     *
     * @param playerID the UUID of the player to add
     * @param lobbyId  the unique identifier for the lobby
     * @param username the username of the player to add
     * @return the GameLobby instance
     * @throws IllegalStateException if the lobby is not a GameLobby
     */
    public synchronized GameLobby addPlayerToLobby(UUID playerID, String lobbyId, String username) throws IllegalStateException {

        GameLobby lobby = lobbyMap.get(lobbyId);

        //Create a new lobby if not exist
        if (lobby == null) {
            lobby = new GameLobby(lobbyId, this);
            lobbyMap.put(lobbyId, lobby);
        }

        Consumer<Packet> sendHandler = tempLobby.getSendHandler(username);
        tempLobby.removePlayer(username);

        lobby.registerPlayer(username, sendHandler);
        handlers.put(playerID, new Pair<>(lobbyId, username));

        return lobby;
    }

    /**
     * Sends a packet to a specific player identified by their UUID.
     *
     * @param id     the UUID of the player to send the packet to
     * @param packet the packet to send
     */
    public void sendToPlayer(UUID id, Packet packet) {
        Pair<String, String> info = handlers.get(id);

        if (info != null) {
            String lobbyId = info.getKey();
            String username = info.getValue();

            if (lobbyId != null) {
                GameLobby lobby = lobbyMap.get(lobbyId);

                if (lobby != null) {
                    lobby.sendToPlayer(username, packet);
                } else {
                    Logger.warn("Attempted to send packet to non-existent lobby: " + lobbyId);
                }
            } else {
                String key = username != null ? username : id.toString();
                tempLobby.sendToPlayer(key, packet);
            }
        } else {
            Logger.warn("Attempted to send packet to non-existent player with id: " + id);
        }
    }

    /**
     * Removes a player from the lobby, if the lobby is empty after the player's removal,
     * the lobby is destroyed.
     *
     * @param id UUID of the Player
     */
    public void removePlayer(UUID id) {

        Timer networkTimer = disconnectionTimers.remove(id);
        if (networkTimer != null) networkTimer.cancel();

        Pair<String, String> info = handlers.remove(id);

        if (info != null) {
            String lobbyId = info.getKey();
            String username = info.getValue();

            Logger.warn(id + " connection lost.");

            if (lobbyId != null) {
                GameLobby lobby = lobbyMap.get(lobbyId);
                if (lobby != null) {
                    lobby.handleDisconnection(username);

                    if (lobby.getPlayerCount() == 0) {
                        lobbyMap.remove(lobbyId);
                        try {
                            lobby.close();
                        } catch (Exception _) {
                        }

                        Logger.info("Close lobby: " + lobbyId + ", game ended or all players are disconnected.");
                    }
                }
            } else {
                tempLobby.removePlayer(username);
            }
        } else {
            Logger.warn("Attempted to remove non-existent player with id: " + id);
        }
    }

    /**
     * Reconnects a player to a lobby, remapping their session.
     *
     * @param username the username of the player to reconnect
     * @param lobby    the lobby to which the player should be reconnected
     * @param playerID the UUID of the player to reconnect
     */
    public void reconnectRemap(String username, GameLobby lobby, UUID playerID) {

        //Recupero dell'handler assegnato durante la connesssione
        Consumer<Packet> sendHandler = tempLobby.getSendHandler(playerID.toString());

        //Rimozione del player dalla lobby iniziale
        tempLobby.removePlayer(username);

        //Pulizia vecchia sessione + timer
        UUID oldUUID = null;
        for (Map.Entry<UUID, Pair<String, String>> entry : handlers.entrySet()) {
            if (username.equals(entry.getValue().getValue())) {
                oldUUID = entry.getKey();
                break;
            }
        }

        if (oldUUID != null) {
            Timer oldTimer = disconnectionTimers.remove(oldUUID);
            if (oldTimer != null) oldTimer.cancel();
            handlers.remove(oldUUID);
        }

        //Registrazione handler nella lobby di gioco
        lobby.registerPlayer(username, sendHandler);

        //Remap
        handlers.put(playerID, new Pair<>(lobby.getLobbyId(), username));

        //HB
        refreshPlayerConnection(playerID);
    }

    /**
     * Handles an event for the player identified by {@code id}.
     *
     * @param id    UUID of the player
     * @param event Event to handle
     * @return the UUID used for subsequent calls or the new deterministic UUID if the event caused a remapping
     */
    public void handleEvent(UUID id, Event event) {
        Pair<String, String> info = handlers.get(id);

        if (info != null) {
            String lobbyId = info.getKey();
            String username = info.getValue();

            if (lobbyId != null) {
                GameLobby lobby = lobbyMap.get(lobbyId);

                if (lobby != null) {
                    synchronized (lobby.getController()) {
                        lobby.handleEvent(username, event, id);
                    }
                } else {
                    Logger.warn("Attempted to handle event for non-existent lobby: " + lobbyId);
                }
            } else {
                tempLobby.handleEvent(username, event, id);
            }
        } else {
            Logger.warn("Attempted to handle event for non-existent player with id: " + id);
        }
    }

    /**
     * Returns the username associated with the given UUID.
     *
     * @param id the UUID of the player
     * @return the username of the player, or null if not found
     */
    public synchronized String getUsername(UUID id) {
        Pair<String, String> info = handlers.get(id);
        return info != null ? info.getValue() : null;
    }

    /**
     * Checks if a player with the specified UUID is currently connected.
     *
     * @param id the UUID of the player to check
     * @return true if the player is connected, false otherwise
     */
    public Boolean hasPlayer(UUID id) {
        return handlers.containsKey(id);
    }

    /**
     * Checks if a player with the specified username is currently connected.
     *
     * @param username the username of the player to check
     * @return true if the player is connected, false otherwise
     */
    public synchronized boolean hasPlayer(String username) {
        if (tempLobby.hasPlayer(username)) return true;

        return lobbyMap.values().stream().anyMatch(lobby -> lobby.hasPlayer(username));
    }

    /**
     * Gets the GameLobby instance for the specified username, if the player is in a lobby.
     *
     * @param username the username of the player
     * @return the GameLobby instance, or null if the player is not in a lobby
     */
    public GameLobby getPlayerLobby(String username) {
        for (GameLobby lobby : lobbyMap.values()) {
            if (lobby.hasPlayer(username)) {
                return lobby;
            }
        }
        return null;
    }

    /**
     * Checks if username is already taken in any lobby, including the initial lobby.
     *
     * @param username the username to checks
     * @return {@code true} if the username is taken, {@code false} otherwise
     */
    public synchronized boolean isUsernameTaken(String username) {
        if (tempLobby.hasPlayer(username)) return true;

        return lobbyMap.values().stream().anyMatch(lobby -> lobby.hasPlayer(username));
    }

    /**
     * Generate a deterministic UUID from the username using MD5.
     *
     * @param username
     * @return the deterministic UUID
     */
    public static UUID uuidFromUsername(String username) {
        return UUID.nameUUIDFromBytes(username.getBytes());
    }

    /**
     * Replace the temporary netID with a deterministic MD5-based UUID derived
     * from the username, and updates all internal mappings.
     *
     * @param netID    the temporary UUID assigned at connection time
     * @param username the chosen username
     */
    public synchronized void setUsername(UUID netID, String username) {
        Pair<String, String> info = handlers.get(netID);

        if (info != null) {
            Consumer<Packet> sendHandler = tempLobby.getSendHandler(netID.toString());
            tempLobby.removePlayer(netID.toString());
            tempLobby.registerPlayer(username, sendHandler);

            handlers.put(netID, new Pair<>(info.getKey(), username));
        } else {
            Logger.warn("Attempted to set username for non-existent player with id: " + username);
        }
    }

    /**
     * Returns a list of available lobbies that are not full.
     *
     * @return a list of lobby IDs for available lobbies
     */
    public synchronized List<String> getAvailableLobbies() {
        return lobbyMap.values().stream()
                .filter(lobby -> lobby.getPlayerCount() < lobby.getController().getMaxPlayers())
                .map(Lobby::getLobbyId)
                .toList();
    }

    /**
     * Gets the GameLobby instance for the specified lobby ID.
     *
     * @param lobbyID the unique identifier of the lobby
     * @return the GameLobby instance, or null if not found
     */
    public synchronized GameLobby getGameLobby(String lobbyID) {
        return lobbyMap.get(lobbyID);
    }

    /**
     * Creates a new GameLobby with the specified lobby ID and maximum number of players, and adds it to the lobby map.
     *
     * @param lobbyID   the unique identifier for the new lobby
     * @param maxPlayer the maximum number of players allowed in the new lobby
     * @return the newly created GameLobby instance
     */
    public synchronized GameLobby createNewLobby(String lobbyID, int maxPlayer) {
        GameLobby newLobby = new GameLobby(lobbyID, this);

        lobbyMap.put(lobbyID, newLobby);
        newLobby.getController().setMaxPlayers(maxPlayer);

        return newLobby;
    }

    /**
     * Destroys the GameLobby with the specified lobby ID, removing it from the lobby map and closing it.
     * Players in the destroyed lobby are moved back to the temporary lobby.
     *
     * @param lobbyID the unique identifier of the lobby to destroy
     */
    public synchronized void destroyGameLobby(String lobbyID) {
        GameLobby lobby = lobbyMap.get(lobbyID);

        if (lobby != null) {
            try {
                for (Map.Entry<UUID, Pair<String, String>> entry : handlers.entrySet()) {
                    Pair<String, String> info = entry.getValue();

                    if (lobbyID.equals(info.getKey())) {
                        tempLobby.registerPlayer(info.getValue(), lobby.getSendHandler(info.getValue()));
                        handlers.put(entry.getKey(), new Pair<>(null, info.getValue()));
                    }
                }

                lobbyMap.remove(lobbyID);
                lobby.close();
            } catch (Exception e) {
                Logger.error("Error while cancelling lobby " + e.getMessage());
            }
        }
    }

    /**
     * Broadcasts the current list of available lobbies to all players in the temporary lobby.
     */
    public synchronized void broadcastLobbyListToWaitingPlayers() {
        handlers.entrySet().stream()
                .filter(entry -> entry.getValue().getKey() == null)
                .forEach(entry -> sendToPlayer(entry.getKey(), new InitLobbyPacket(lobbiesStatus(), entry.getKey(), true)));
    }

    /**
     * Returns the current status of all lobbies, including their IDs and player counts.
     *
     * @return a LobbyStatusDTO containing the status of all lobbies
     */
    public LobbyStatusDTO lobbiesStatus() {
        List<LobbyStatusDTO.LobbyEntryDTO> entries = lobbyMap.values().stream()
                .map(GameLobby::getStatus)
                .toList();

        return new LobbyStatusDTO(entries);
    }

    /**
     * Closes network connectors and releases resources.
     */
    public synchronized void close() {
        Logger.info("Shutting down ConnectionManager...");
        try {
            for (Timer timer : disconnectionTimers.values()) {
                timer.cancel();
            }
        } catch (Exception e) {
            Logger.error("Error while cancelling disconnection timers: " + e.getMessage());
        }

        try {
            for (GameLobby lobby : lobbyMap.values()) {
                lobby.close();
            }
        } catch (Exception e) {
            Logger.error("Error while closing lobbies: " + e.getMessage());
        }

        try {
            tempLobby.close();
        } catch (Exception e) {
            Logger.error("Error while closing temporary lobby: " + e.getMessage());
        }

        socketConnector.close();
        rmiConnector.close();
        handlers.clear();
    }

    /**
     * Singleton pattern: creates or retrieves the single instance of ConnectionManager.
     */
    private static ConnectionManager instance;

    /**
     * Initializes the ConnectionManager with specified ports and controller, starting network services.
     *
     * @param socketPort Port for socket connection
     * @param rmiPort    Port for RMI connection
     * @return The instance of the connection manager
     * @throws IOException
     */
    public static ConnectionManager create(int socketPort, int rmiPort) throws IOException {
        instance = new ConnectionManager(socketPort, rmiPort);
        return instance;
    }

    /**
     * Retrieves the singleton instance of ConnectionManager.
     *
     * @return Instance of the connection manager
     */
    public static ConnectionManager getInstance() {
        return instance;
    }
}

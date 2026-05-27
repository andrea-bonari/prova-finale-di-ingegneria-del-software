package it.polimi.ingsw.Network.server;

import it.polimi.ingsw.Network.common.events.Event;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.Lobby.GameLobby;
import it.polimi.ingsw.Network.server.Lobby.Lobby;
import it.polimi.ingsw.Network.server.connectors.RMIConnector;
import it.polimi.ingsw.Network.server.connectors.SocketConnector;
import it.polimi.ingsw.Utils.Logger;
import javafx.util.Pair;

import java.io.IOException;
import java.net.Inet4Address;
import java.util.*;
import java.util.function.Consumer;

/**
 * Tracks active players and provides message routing utilities for the server.
 */
public class ConnectionManager {
    private final Lobby tempLobby = new Lobby(null, this);
    private final HashMap<String, GameLobby> lobbyMap = new HashMap<>();
    private final HashMap<UUID, Pair<String, String>> handlers = new HashMap<>();
    private final SocketConnector socketConnector;
    private final RMIConnector rmiConnector;
    private final HashMap<UUID, Timer> disconnectionTimers = new HashMap<>();
	private final HashMap<UUID, UUID> uuidRemap=new HashMap<>();

    /**
     * Starts socket and RMI connectors and prepares the routing table.
     *
     * @param socketPort TCP port for socket connections
     * @param rmiPort RMI registry port
     * @throws IOException when socket binding fails
     */
    private ConnectionManager(int socketPort, int rmiPort) throws IOException {
        socketConnector = new SocketConnector(socketPort, this);
        rmiConnector = new RMIConnector(rmiPort, this);
        socketConnector.start();

		Logger.info("Server is running on ip:"+Inet4Address.getLocalHost().getHostAddress()+", socket port:"+socketPort+", RMI port:"+rmiPort);
    }

    public void refreshPlayerConnection(UUID netUUID) {
        Timer timer = disconnectionTimers.get(netUUID);
        if (timer != null) {
            timer.cancel();
        }

        Timer newTimer = new Timer();
        newTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                Logger.warn("Player with UUID " + netUUID + " disconnected due to timeout.");
                removePlayer(netUUID);
            }
        }, 30000);

        disconnectionTimers.put(netUUID, newTimer);
    }

    public synchronized void registerNewPlayer(UUID netUUID, Consumer<Packet> sendHandler) {
        tempLobby.registerPlayer(netUUID.toString(), sendHandler);
        handlers.put(netUUID, new Pair<>(null, null));
        refreshPlayerConnection(netUUID);

		Logger.info("New connection registered with UUID: "+netUUID);
    }

    public synchronized GameLobby addPlayerToLobby(UUID playerID, String lobbyId, String username) throws IllegalStateException {

		GameLobby lobby=lobbyMap.get(lobbyId);

		//Create a new lobby if not exist
		if(lobby==null)
		{
			lobby=new GameLobby(lobbyId, this);
			lobbyMap.put(lobbyId, lobby);
		}

        Consumer<Packet> sendHandler = tempLobby.getSendHandler(username);
        tempLobby.removePlayer(username);

        lobby.registerPlayer(username, sendHandler);
        handlers.put(playerID, new Pair<>(lobbyId, username));

        return lobby;
    }

    public void sendToPlayer(UUID id, Packet packet) {
        Pair<String, String> info = handlers.get(id);

        if(info != null) {
            String lobbyId = info.getKey();
			String username=info.getValue();

            if(lobbyId != null) {
                GameLobby lobby = lobbyMap.get(lobbyId);

                if(lobby != null) {
                    lobby.sendToPlayer(username, packet);
                } else {
                    Logger.warn("Attempted to send packet to non-existent lobby: " + lobbyId);
                }
            } else {
                tempLobby.sendToPlayer(username, packet);
            }
        } else {
            Logger.warn("Attempted to send packet to non-existent player with id: " + id);
        }
    }

    public void removePlayer(UUID id) {
		uuidRemap.values().remove(id);
        Pair<String, String> info = handlers.remove(id);

        if(info != null) {
            String lobbyId = info.getKey();
            String username = info.getValue();

            if(lobbyId != null) {
                GameLobby lobby = lobbyMap.get(lobbyId);
                if(lobby != null) {
                    lobby.removePlayer(username);

                    if(lobby.getPlayerCount() == 0) {
                        lobbyMap.remove(lobbyId);
                        try { lobby.close(); } catch (Exception _) {}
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
	 * Handles an event for the player identified by {@code id}.
	 * @param id
	 * @param event
	 * @return the UUID used for subsequent calls or the new deterministic UUID if the event caused a remapping
	 */
    public UUID handleEvent(UUID id, Event event) {
        Pair<String, String> info = handlers.get(id);

        if(info != null) {
            String lobbyId = info.getKey();
            String username = info.getValue();

            if(lobbyId != null) {
                GameLobby lobby = lobbyMap.get(lobbyId);

                if(lobby != null) {
                    synchronized (lobby.getController()) {
                        lobby.handleEvent(username, event, id);
                    }
                } else {
                    Logger.warn("Attempted to handle event for non-existent lobby: " + lobbyId);
                }
            } else {
                tempLobby.handleEvent(username, event, id);
            }

			return uuidRemap.getOrDefault(id, id);
        } else {
            Logger.warn("Attempted to handle event for non-existent player with id: " + id);
			return id;
        }
    }
    
    public synchronized String getUsername(UUID id) {
        Pair<String, String> info = handlers.get(id);
        return info != null ? info.getValue() : null;
    }

    public Boolean hasPlayer(UUID id) {
        return handlers.containsKey(id);
    }

	/**
	 * Checks if username is already taken in any lobby, including the initial lobby.
	 * @param username the username to checks
	 * @return {@code true} if the username is taken, {@code false} otherwise
	 */
	public synchronized boolean isUsernameTaken(String username)
	{
		if(tempLobby.hasPlayer(username)) return true;

		return lobbyMap.values().stream().anyMatch(lobby -> lobby.hasPlayer(username));
	}

	/**
	 * Generate a deterministic UUID from the username using MD5.
	 * @param username
	 * @return the deterministic UUID
	 */
	public static UUID uuidFromUsername(String username)
	{
		return UUID.nameUUIDFromBytes(username.getBytes());
	}

	/**
	 * Replace the temporary netID with a deterministic MD5-based UUID derived
	 * from the username, and updates all internal mappings.
	 * @param netID the temporary UUID assigned at connection time
	 * @param username the chosen username
	 * @return the new deterministic UUID, or {@code null} if netID was not found
	 */
    public synchronized UUID setUsername(UUID netID, String username) {
        Pair<String, String> info = handlers.get(netID);

        if(info != null) {
			if(isUsernameTaken(username))
			{
				Logger.warn("Username already taken.");
				return null;
			}

			UUID userID=uuidFromUsername(username);

			Consumer<Packet> sendHandler=tempLobby.getSendHandler(netID.toString());
			tempLobby.removePlayer(netID.toString());
			tempLobby.registerPlayer(username, sendHandler);

			//remove old disconnection timer and rekey it under the new UUID
			Timer oldTimer=disconnectionTimers.remove(netID);
			if(oldTimer!=null) oldTimer.cancel();

			handlers.remove(netID);
			handlers.put(userID, new Pair<>(info.getKey(), username));
			uuidRemap.put(netID, userID);
			refreshPlayerConnection(userID);

			Logger.info("UUID remapped: "+netID+" -> "+userID);
			return userID;
        } else {
            Logger.warn("Attempted to set username for non-existent player with id: " + username);
			return null;
        }
    }

	public synchronized List<String> getAvailableLobbies()
	{
		return lobbyMap.values().stream()
				.filter(lobby -> lobby.getPlayerCount()<lobby.getController().getMaxPlayers())
				.map(Lobby::getLobbyId)
				.toList();
	}

	public synchronized GameLobby getGameLobby(String lobbyID) {
		return lobbyMap.get(lobbyID);
	}

	public synchronized GameLobby createNewLobby(String lobbyID, int maxPlayer) {
		GameLobby newLobby=new GameLobby(lobbyID, this);

		newLobby.getController().setMaxPlayers(maxPlayer);
		lobbyMap.put(lobbyID, newLobby);

		return newLobby;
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
     * @param socketPort
     * @param rmiPort
     * @return
     * @throws IOException
     */
    public static ConnectionManager create(int socketPort, int rmiPort) throws IOException {
        instance = new ConnectionManager(socketPort, rmiPort);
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

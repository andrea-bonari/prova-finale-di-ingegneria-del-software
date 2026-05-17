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
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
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

    public synchronized void registerNewPlayer(UUID netUUID, Consumer<Packet> sendHandler) {
        tempLobby.registerPlayer(netUUID.toString(), sendHandler);
        handlers.put(netUUID, new Pair<>(null, netUUID.toString()));

		Logger.info("New connection registered with UUID: "+netUUID);
    }

    public synchronized GameLobby addPlayerToLobby(UUID id, String lobbyId, String username) throws IllegalStateException {

		GameLobby lobby=lobbyMap.get(lobbyId);

		if(lobby==null)
		{
			lobby=new GameLobby(lobbyId, this);
			lobbyMap.put(lobbyId, lobby);
		}

		String tempNetID=handlers.get(id).getValue();
        Consumer<Packet> sendHandler = tempLobby.getSendHandler(tempNetID);

		if(sendHandler==null) sendHandler=tempLobby.getSendHandler(id.toString());

        tempLobby.removePlayer(tempNetID);
		tempLobby.removePlayer(id.toString());

        lobby.registerPlayer(username, sendHandler);
        handlers.put(id, new Pair<>(lobbyId, username));

        return lobby;
    }

    public void sendToPlayer(UUID id, Packet packet) {
        Pair<String, String> info = handlers.get(id);

        if(info != null) {
            String lobbyId = info.getKey();
            String username = info.getValue();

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

    public void handleEvent(UUID id, Event event) {
        Pair<String, String> info = handlers.get(id);

        if(info != null) {
            String lobbyId = info.getKey();
            String username = info.getValue();

            if(lobbyId != null) {
                GameLobby lobby = lobbyMap.get(lobbyId);

                if(lobby != null) {
                    lobby.handleEvent(username, event, id);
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
    
    public synchronized String getUsername(UUID id) {
        Pair<String, String> info = handlers.get(id);
        return info != null ? info.getValue() : null;
    }

    public Boolean hasPlayer(UUID id) {
        return handlers.containsKey(id);
    }

    public synchronized String setUsername(UUID id, String username) {
        Pair<String, String> info = handlers.get(id);

        if(info != null) {
			String oldUsername=info.getValue();
			String lobbyID=info.getKey();

            handlers.put(id, new Pair<>(lobbyID, username));

			if(lobbyID!=null) {
				GameLobby lobby=lobbyMap.get(lobbyID);
				if(lobby!=null) {
					Consumer<Packet> handler=lobby.getSendHandler(oldUsername);
					tempLobby.removePlayer(oldUsername);
					tempLobby.registerPlayer(username, handler);
				}
			}
			else {
				Consumer<Packet> handler=tempLobby.getSendHandler(oldUsername);
				tempLobby.removePlayer(oldUsername);
				tempLobby.registerPlayer(username, handler);
			}
            
            return oldUsername;
        } else {
            Logger.warn("Attempted to set username for non-existent player with id: " + id);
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

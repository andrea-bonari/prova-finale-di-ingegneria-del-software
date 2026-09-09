package it.polimi.ingsw.network.server.lobby;

import it.polimi.ingsw.controller.Controller;
import it.polimi.ingsw.dtos.DTOMapper;
import it.polimi.ingsw.dtos.DatabaseDTO;
import it.polimi.ingsw.dtos.LobbyStatusDTO;
import it.polimi.ingsw.events.handlers.GameEventBroker;
import it.polimi.ingsw.events.handlers.GameFSM;
import it.polimi.ingsw.model.Game;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.common.events.Event;
import it.polimi.ingsw.network.common.events.Event.EventSender;
import it.polimi.ingsw.network.common.packets.EndGamePacket;
import it.polimi.ingsw.network.common.packets.GamePacket;
import it.polimi.ingsw.network.common.packets.LobbyStatusPacket;
import it.polimi.ingsw.network.common.packets.Packet;
import it.polimi.ingsw.network.server.ConnectionManager;
import it.polimi.ingsw.utils.Database;
import it.polimi.ingsw.utils.Logger;

import java.util.*;
import java.util.function.Consumer;

/**
 * Represents a game lobby where players can join, play the game, and handle disconnections and reconnections. The GameLobby class manages the game state through a Controller, tracks disconnected players, and handles events related to player actions and game progression.
 */
public class GameLobby extends Lobby {
    private final Controller controller;
    private final Set<String> disconnectedPlayers;
    private Timer soloTimer = null;
    private final int SOLO_TIMEOUT = 30000;
    private Timer emptyLobbyTimer = null;
    private final int EMPTY_TIMEOUT = 10000;

    /**
     * Constructs a new GameLobby with the specified lobby identifier and connection manager. Initializes the game controller, event broker, and sets up the game finite state machine (FSM). Also initializes the set of disconnected players.
     *
     * @param lobbyId           the unique identifier for the lobby
     * @param connectionManager the connection manager responsible for managing player connections and events
     */
    public GameLobby(String lobbyId, ConnectionManager connectionManager) {
        super(lobbyId, connectionManager);

        Game game = new Game();
        GameEventBroker eventBroker = new GameEventBroker();
        this.controller = new Controller(game, eventBroker);
        this.controller.setGameFSM(new GameFSM(this.controller, eventBroker));
        this.disconnectedPlayers = new HashSet<>();
    }

    /**
     * Returns the current status of the lobby, including the lobby identifier, the list of player nicknames, and the maximum number of players allowed in the lobby. This method creates a LobbyEntryDTO object that encapsulates the relevant information about the lobby's state.
     *
     * @return a LobbyEntryDTO object representing the current status of the lobby
     */
    public LobbyStatusDTO.LobbyEntryDTO getStatus() {
        return new LobbyStatusDTO.LobbyEntryDTO(
                this.getLobbyId(),
                this.controller.getPlayers().stream().map(Player::getNickname).toList(),
                this.controller.getMaxPlayers()
        );
    }

    /**
     * Registers a player in the lobby with the specified username and send handler. If the player was previously disconnected, it handles their reconnection. If the game has already started, it throws an IllegalStateException. Otherwise, it registers the player using the superclass method.
     *
     * @param username    the username of the player to register
     * @param sendHandler a Consumer that handles sending packets to the player
     * @throws IllegalStateException if the game has already started and the player cannot be registered
     */
    @Override
    public synchronized void registerPlayer(String username, Consumer<Packet> sendHandler) throws IllegalStateException {

        if (disconnectedPlayers.contains(username)) {
            super.registerPlayer(username, sendHandler);
            handleReconnection(username);
            return;
        }

        if (controller.hasGameStarted()) {
            throw new IllegalStateException("Lobby has already started the game");
        }

        super.registerPlayer(username, sendHandler);
    }

    /**
     * Handles an event sent by a player in the lobby. The method synchronizes on the controller to ensure thread safety while executing the event. It creates an EventSender object with the player's UUID and username, and then executes the event using the provided connection manager and lobby context.
     *
     * @param username the username of the player sending the event
     * @param event    the event to be handled
     * @param playerId the UUID of the player sending the event
     */
    @Override
    public void handleEvent(String username, Event event, UUID playerId) {
        synchronized (controller) {
            event.execute(connectionManager, this, new EventSender(playerId, username));
        }
    }

    /**
     * Handles the disconnection of a player from the lobby. If the player was already disconnected, it does nothing. If the game has not started, it removes the player from the controller and the lobby, broadcasts the updated lobby status, and destroys the lobby if it becomes empty. If the game has started, it marks the player as disconnected in the controller and manages the game state accordingly, including handling solo player scenarios and starting timers for empty lobbies.
     *
     * @param username the username of the player disconnecting
     */
    public void handleDisconnection(String username) {
        synchronized (controller) {
            if (disconnectedPlayers.contains(username)) return;

            if (!controller.hasGameStarted()) {
                controller.removePlayer(username);
                removePlayer(username);

                broadcast(new LobbyStatusPacket(getStatus()));

                if (controller.getPlayers().isEmpty()) connectionManager.destroyGameLobby(getLobbyId());

                return;
            }

            boolean wasCurrentPlayer = controller.getCurrentPlayer().getNickname().equals(username);
            controller.disconnect(controller.getPlayer(username));
            disconnectedPlayers.add(username);

            //Gestione disconnessione (1. se era suo turno notifica, 2. disconnessione silenzisa)
            if (wasCurrentPlayer) {
                //Se era ultimo del turno, forza cambio stato
                if (controller.getPlayerOrder().isEmpty()) controller.skipState();

                broadcast(new GamePacket(controller.gameSnapshot()));
            }

            int activePlayers = controller.getPlayers().size() - disconnectedPlayers.size();

            if (activePlayers == 0) {
                if (soloTimer != null) {
                    soloTimer.cancel();
                    soloTimer = null;
                }

                if (emptyLobbyTimer == null) {
                    Logger.info("Lobby " + getLobbyId() + " is empty. Start remove timer.");
                    emptyLobbyTimer = new Timer();
                    emptyLobbyTimer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            synchronized (controller) {
                                if (controller.getPlayers().size() - disconnectedPlayers.size() == 0) {
                                    Logger.info("Closing lobby: " + getLobbyId());
                                    connectionManager.destroyGameLobby(getLobbyId());
                                }
                            }
                        }
                    }, EMPTY_TIMEOUT);
                    return;
                }
            }

            if (activePlayers == 1) {

                if (soloTimer == null) {
                    soloTimer = new Timer();
                    soloTimer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            synchronized (controller) {
                                endGameForSoloPlayer();
                            }
                        }
                    }, SOLO_TIMEOUT);
                } else {
                    soloTimer.cancel();
                    soloTimer = null;
                }
            }

        }
    }

    /**
     * Handles the reconnection of a player to the lobby. If the player was previously disconnected, it cancels any timers related to empty lobbies, removes the player from the disconnected players set, reconnects the player in the controller, and broadcasts the updated game state to all players in the lobby. If there is a solo timer running, it cancels that timer as well.
     *
     * @param username the username of the player reconnecting
     */
    public void handleReconnection(String username) {
        synchronized (controller) {

            if (emptyLobbyTimer != null) {
                emptyLobbyTimer.cancel();
                emptyLobbyTimer = null;
            }

            disconnectedPlayers.remove(username);
            controller.reconnect(controller.getPlayer(username));
            broadcast(new GamePacket(controller.gameSnapshot()));

            if (soloTimer != null) {
                soloTimer.cancel();
                soloTimer = null;
            }
        }
    }

    /**
     * Ends the game for the last remaining player in a solo scenario. It calculates the final score for the last player standing, updates the database with their score, and broadcasts an EndGamePacket to all players in the lobby. Finally, it destroys the game lobby to clean up resources.
     * This method is called when there is only one active player left in the game, and it ensures that the game concludes properly, allowing the last player to receive their final score and leaderboard information.
     * It is synchronized to ensure thread safety when accessing the controller and managing the game state.
     */
    public void endGameForSoloPlayer() {
        Player lastManStanding = controller.getPlayers()
                .stream()
                .filter(p -> !disconnectedPlayers.contains(p.getNickname()))
                .findFirst()
                .orElse(null);

        if (lastManStanding == null) return;

        lastManStanding.calculateFinalScore();
        controller.lastManStandingToDB(lastManStanding);

        controller.getPlayers()
                .stream()
                .filter(p -> !disconnectedPlayers.contains(p.getNickname()))
                .findFirst().ifPresent(winner -> broadcast(new EndGamePacket(DTOMapper.toDTO(List.of(winner)),
                        new DatabaseDTO(Database.getInstance().getLeaderBoard(controller.getMaxPlayers())))));

        connectionManager.destroyGameLobby(getLobbyId());
    }

    /**
     * Returns the controller associated with the game lobby. The controller manages the game logic, including player actions, game state transitions, and event handling. This method provides access to the controller for external components that may need to interact with the game logic or retrieve information about the current game state.
     *
     * @return the controller associated with the game lobby
     */
    public Controller getController() {
        return controller;
    }

    /**
     * Checks if a player with the specified username is present in the game lobby. This method searches through the list of players managed by the controller and returns true if a player with the given username exists, or false otherwise. It is synchronized to ensure thread safety when accessing the controller's player list.
     *
     * @param username the username of the player to check for presence in the lobby
     * @return true if a player with the specified username is present in the lobby, false otherwise
     */
    public synchronized boolean hasPlayer(String username) {
        return getController().getPlayers().stream().anyMatch(p -> p.getNickname().equals(username));
    }
}

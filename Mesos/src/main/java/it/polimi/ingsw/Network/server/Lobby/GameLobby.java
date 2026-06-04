package it.polimi.ingsw.Network.server.Lobby;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.DTOs.DTOMapper;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LeaderBoardDTO;
import it.polimi.ingsw.Events.Handlers.GameEventBroker;
import it.polimi.ingsw.Events.Handlers.GameFSM;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.events.Event;
import it.polimi.ingsw.Network.common.events.Event.EventSender;
import it.polimi.ingsw.Network.common.packets.EndGamePacket;
import it.polimi.ingsw.Network.common.packets.GamePacket;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;

import java.util.*;
import java.util.function.Consumer;

public class GameLobby extends Lobby {
    private final Controller controller;
    private final Set<String> disconnectedPlayers;
    private Timer soloTimer = null;
    private final int SOLO_TIMEOUT = 30000;

    public GameLobby(String lobbyId, ConnectionManager connectionManager) {
        super(lobbyId, connectionManager);

        Game game = new Game();
        GameEventBroker eventBroker = new GameEventBroker();
        this.controller = new Controller(game, eventBroker);
        this.controller.setGameFSM(new GameFSM(this.controller, eventBroker));
        this.disconnectedPlayers = new HashSet<>();
    }

    @Override
    public synchronized void registerPlayer(String username, Consumer<Packet> sendHandler) throws IllegalStateException {
        if (disconnectedPlayers.contains(username)) {
            handleReconnection(username);
            return;
        }

        if(controller.hasGameStarted()) {
            throw new IllegalStateException("Lobby has already started the game");
        }

        super.registerPlayer(username, sendHandler);
    }

    @Override
    public void handleEvent(String username, Event event, UUID playerId)
    {
        synchronized (controller) {
            event.execute(connectionManager, this, new EventSender(playerId, username));
        }
    }

    public void handleDisconnection(String username) {
        synchronized (controller) {
            controller.disconnect(controller.getPlayer(username));
            disconnectedPlayers.add(username);
            skipIfNeeded();
        }
    }

    public void handleReconnection(String username) {
        synchronized (controller) {
            controller.reconnect(controller.getPlayer(username));
            disconnectedPlayers.remove(username);
        }
    }

    public void skipIfNeeded() {
        if (!controller.isGameOver()) return;

        long connected = controller.getPlayers()
                .stream()
                .filter(p -> !disconnectedPlayers.contains(p.getNickname()))
                .count();

        if (connected == 1) {
            if (soloTimer==null) {
                soloTimer = new Timer();
                soloTimer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        synchronized (controller) {
                            endGameForSoloPlayer();
                        }
                    }
                }, SOLO_TIMEOUT);
            }
            return;
        }

        if (soloTimer!=null) {
            soloTimer.cancel();
            soloTimer = null;
        }

        Player currentPlayer = controller.getCurrentPlayer();
        if (!disconnectedPlayers.contains(currentPlayer.getNickname())) return;

        skipIfNeeded();
        broadcast(new GamePacket(controller.gameSnapshot()));

    }

    public void endGameForSoloPlayer() {
        Player winner = controller.getPlayers()
                .stream()
                .filter(p -> !disconnectedPlayers.contains(p.getNickname()))
                .findFirst()
                .orElse(null);

        if (winner != null) {
            broadcast(new EndGamePacket(DTOMapper.toDTO(List.of(winner))));
        }
    }

    public Controller getController() {
        return controller;
    }

    public synchronized boolean hasPlayer(String username) {
        return getController().getPlayers().stream().anyMatch(p -> p.getNickname().equals(username));
    }
}

package it.polimi.ingsw.Network.server.Lobby;

import java.util.UUID;
import java.util.function.Consumer;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.Handlers.GameEventBroker;
import it.polimi.ingsw.Events.Handlers.GameFSM;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Network.common.events.Event;
import it.polimi.ingsw.Network.common.events.Event.EventSender;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;

public class GameLobby extends Lobby {
    private Controller controller;

    public GameLobby(String lobbyId, ConnectionManager connectionManager) {
        super(lobbyId, connectionManager);

        Game game = new Game();
        GameEventBroker eventBroker = new GameEventBroker();
        Controller controller = new Controller(game, eventBroker);
        controller.setGameFSM(new GameFSM(controller, eventBroker));

        this.controller = controller;
    }

    @Override
    public synchronized void registerPlayer(String username, Consumer<Packet> sendHandler) throws IllegalStateException {
        if(!controller.hasGameStarted()) {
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

    public Controller getController() {
        return controller;
    }
}

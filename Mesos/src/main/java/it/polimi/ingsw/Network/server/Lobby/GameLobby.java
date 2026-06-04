package it.polimi.ingsw.Network.server.Lobby;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.Events.Handlers.GameEventBroker;
import it.polimi.ingsw.Events.Handlers.GameFSM;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.events.Event;
import it.polimi.ingsw.Network.common.events.Event.EventSender;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;

import java.util.UUID;
import java.util.function.Consumer;

public class GameLobby extends Lobby {
    private final Controller controller;

    public GameLobby(String lobbyId, ConnectionManager connectionManager) {
        super(lobbyId, connectionManager);

        Game game = new Game();
        GameEventBroker eventBroker = new GameEventBroker();
        this.controller = new Controller(game, eventBroker);
        this.controller.setGameFSM(new GameFSM(this.controller, eventBroker));
    }

	public LobbyStatusDTO.LobbyEntryDTO getStatus()
	{
		return new LobbyStatusDTO.LobbyEntryDTO(
				this.getLobbyId(),
				this.controller.getPlayers().stream().map(Player::getNickname).toList(),
				this.controller.getMaxPlayers()
		);
	}

    @Override
    public synchronized void registerPlayer(String username, Consumer<Packet> sendHandler) throws IllegalStateException {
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

	public synchronized boolean hasPlayer(String username)
	{
		return getController().getPlayers().stream().anyMatch(p -> p.getNickname().equals(username));
	}

    public Controller getController() {
        return controller;
    }
}

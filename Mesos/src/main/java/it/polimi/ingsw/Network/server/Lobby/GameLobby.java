package it.polimi.ingsw.Network.server.Lobby;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.DTOs.DTOMapper;
import it.polimi.ingsw.DTOs.DatabaseDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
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
import it.polimi.ingsw.Utils.Database;
import it.polimi.ingsw.Utils.Logger;

import java.util.*;
import java.util.function.Consumer;

public class GameLobby extends Lobby {
    private final Controller controller;
    private final Set<String> disconnectedPlayers;
    private Timer soloTimer = null;
	private final int SOLO_TIMEOUT = 30000;
	private Timer emptyLobbyTimer=null;
	private final int EMPTY_TIMEOUT=10000;

    public GameLobby(String lobbyId, ConnectionManager connectionManager) {
        super(lobbyId, connectionManager);

        Game game = new Game();
        GameEventBroker eventBroker = new GameEventBroker();
        this.controller = new Controller(game, eventBroker);
        this.controller.setGameFSM(new GameFSM(this.controller, eventBroker));
        this.disconnectedPlayers = new HashSet<>();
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

        synchronized (controller) {
            if (controller.getPlayer(username) != null && controller.getPlayer(username).unstable) {
                super.registerPlayer(username, sendHandler);
                handleReconnection(username);
                return;
            }
        }

        if (disconnectedPlayers.contains(username)) {
//            removePlayer(username);
            super.registerPlayer(username, sendHandler);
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

			boolean wasCurrentPlayer=controller.getCurrentPlayer().getNickname().equals(username);
			controller.disconnect(controller.getPlayer(username));
			disconnectedPlayers.add(username);

			//Gestione disconnessione (1. se era suo turno notifica, 2. disconnessione silenzisa)
			if (wasCurrentPlayer)
			{
				//Se era ultimo del turno, forza cambio stato
				if (controller.getPlayerOrder().isEmpty()) controller.skipState();

				broadcast(new GamePacket(controller.gameSnapshot()));
			}

			int activePlayers=controller.getPlayers().size()-disconnectedPlayers.size();

			if(activePlayers==0)
			{
				if(soloTimer!=null)
				{
					soloTimer.cancel();
					soloTimer=null;
				}

				if(emptyLobbyTimer==null)
				{
					Logger.info("Lobby "+getLobbyId()+" is empty. Start remove timer.");
					emptyLobbyTimer=new Timer();
					emptyLobbyTimer.schedule(new TimerTask() {
						@Override
						public void run()
						{
							synchronized(controller)
							{
								if(controller.getPlayers().size()-disconnectedPlayers.size()==0)
								{
									Logger.info("Closing lobby: "+getLobbyId());
									connectionManager.destroyGameLobby(getLobbyId());
								}
							}
						}
					}, EMPTY_TIMEOUT);
					return;
				}
			}

            if(activePlayers==1)
			{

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
                } else {
                    soloTimer.cancel();
                    soloTimer = null;
                }
            }

        }
    }

    public void handleReconnection(String username) {
        synchronized (controller) {

            if (controller.getPlayer(username).unstable) {
                controller.getPlayer(username).unstable = false;
                sendToPlayer(username, new GamePacket(controller.gameSnapshot()));
                return;
            }

			if(emptyLobbyTimer!=null)
			{
				emptyLobbyTimer.cancel();
				emptyLobbyTimer=null;
			}

			disconnectedPlayers.remove(username);
			controller.reconnect(controller.getPlayer(username));
			broadcast(new GamePacket(controller.gameSnapshot()));

			if(soloTimer!=null)
			{
				soloTimer.cancel();
				soloTimer=null;
			}
        }
    }

    public void endGameForSoloPlayer() {
        Player lastManStanding = controller.getPlayers()
                .stream()
                .filter(p -> !disconnectedPlayers.contains(p.getNickname()))
				.findFirst()
				.orElse(null);

		if(lastManStanding==null) return;

        lastManStanding.calculateFinalScore();
        controller.lastManStandingToDB(lastManStanding);

        controller.getPlayers()
                .stream()
                .filter(p -> !disconnectedPlayers.contains(p.getNickname()))
                .findFirst().ifPresent(winner -> broadcast(new EndGamePacket(DTOMapper.toDTO(List.of(winner)),
						new DatabaseDTO(Database.getInstance().getLeaderBoard(controller.getMaxPlayers())))));
    }

    public Controller getController() {
        return controller;
    }

	public synchronized boolean hasPlayer(String username)
	{
		return getController().getPlayers().stream().anyMatch(p -> p.getNickname().equals(username));
	}
}

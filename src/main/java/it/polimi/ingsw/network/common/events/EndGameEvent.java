package it.polimi.ingsw.network.common.events;

import it.polimi.ingsw.controller.Controller;
import it.polimi.ingsw.dtos.DTOMapper;
import it.polimi.ingsw.dtos.DatabaseDTO;
import it.polimi.ingsw.network.common.packets.EndGamePacket;
import it.polimi.ingsw.network.common.packets.ErrorPacket;
import it.polimi.ingsw.network.server.ConnectionManager;
import it.polimi.ingsw.network.server.lobby.GameLobby;
import it.polimi.ingsw.network.server.lobby.Lobby;
import it.polimi.ingsw.utils.Database;

/**
 * Event representing the end of a game, responsible for broadcasting the final leaderboard to all players in the lobby and cleaning up the game lobby.
 */
public class EndGameEvent implements Event {
    /**
     * Executes the end game logic by broadcasting the final leaderboard to all players in the lobby and destroying the game lobby.
     *
     * @param connectionManager the server's connection manager, for sending responses or broadcasting
     * @param lobby             the lobby context in which the event is executed
     * @param sender            the unique identifier of the player who sent the event
     */
    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, Event.EventSender sender) {
        try {
            GameLobby gameLobby = lobby.asGameLobby();
            Controller controller = gameLobby.getController();

            lobby.broadcast(new EndGamePacket(DTOMapper.toDTO(controller.getLeaderBoard()),
                    new DatabaseDTO(Database.getInstance().getLeaderBoard(lobby.getPlayerCount()))));

            connectionManager.destroyGameLobby(lobby.getLobbyId());
        } catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new ErrorPacket("Failed to execute EndGameEvent: " + e.getMessage()));
        }
    }
}
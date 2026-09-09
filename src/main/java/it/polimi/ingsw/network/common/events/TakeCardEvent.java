package it.polimi.ingsw.network.common.events;

import it.polimi.ingsw.controller.Controller;
import it.polimi.ingsw.dtos.DTOMapper;
import it.polimi.ingsw.dtos.DatabaseDTO;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.common.packets.EndGamePacket;
import it.polimi.ingsw.network.common.packets.ErrorPacket;
import it.polimi.ingsw.network.common.packets.GamePacket;
import it.polimi.ingsw.network.server.ConnectionManager;
import it.polimi.ingsw.network.server.lobby.GameLobby;
import it.polimi.ingsw.network.server.lobby.Lobby;
import it.polimi.ingsw.utils.Database;

import java.util.List;

/**
 * Event sent by the client to request taking one or more cards from the board. This event handles the logic for taking cards, updating the game state, and broadcasting the updated state to all players in the lobby. If the game ends as a result of this action, it also handles broadcasting the final leaderboard and cleaning up the game lobby.
 */
public class TakeCardEvent implements Event {
    private final List<String> cardIds;

    /**
     * Constructs a new TakeCardEvent with the specified list of card identifiers.
     *
     * @param cardIds the list of identifiers of the cards to be taken from the board
     */
    public TakeCardEvent(List<String> cardIds) {
        this.cardIds = cardIds;
    }

    /**
     * Executes the take card event logic by taking the specified cards from the board in the controller, updating the game state, and broadcasting the updated state to all players in the lobby. If the game ends as a result of this action, it also broadcasts the final leaderboard and cleans up the game lobby.
     *
     * @param connectionManager the server's connection manager, for sending responses or broadcasting
     * @param lobby             the lobby context in which the event is executed
     * @param sender            the unique identifier of the player who sent the event
     */
    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        try {
            GameLobby gameLobby = lobby.asGameLobby();
            Controller controller = gameLobby.getController();

            Player player = controller.getPlayer(sender.username());

            if (player == null) {
                connectionManager.sendToPlayer(sender.uuid(),
                        new ErrorPacket("Player not found in controller"));
                return;
            }

            controller.takeCards(player, cardIds);

            if (controller.isGameOver()) {
                lobby.broadcast(new EndGamePacket(DTOMapper.toDTO(controller.getLeaderBoard()),
                        new DatabaseDTO(Database.getInstance().getLeaderBoard(lobby.getPlayerCount())))); // This looks like SPASS
                // APPROVED BY ACHILLE FRIGERI
                connectionManager.destroyGameLobby(lobby.getLobbyId());
            } else
                lobby.broadcast(new GamePacket(controller.gameSnapshot()));

        } catch (Exception e) {
            e.printStackTrace();
            connectionManager.sendToPlayer(sender.uuid(),
                    new ErrorPacket("Failed to execute TakeCardEvent: " + e.getMessage()));
        }
    }
}
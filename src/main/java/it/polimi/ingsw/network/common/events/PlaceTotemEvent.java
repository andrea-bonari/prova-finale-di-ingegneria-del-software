package it.polimi.ingsw.network.common.events;

import it.polimi.ingsw.controller.Controller;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.common.packets.*;
import it.polimi.ingsw.network.server.ConnectionManager;
import it.polimi.ingsw.network.server.lobby.GameLobby;
import it.polimi.ingsw.network.server.lobby.Lobby;

/**
 * Event sent by the client to request placing a totem on the board.
 */
public class PlaceTotemEvent implements Event {
    private final char pathID;

    /**
     * Constructs a new PlaceTotemEvent with the specified path identifier.
     *
     * @param pathID the identifier of the path card where the totem should be placed
     */
    public PlaceTotemEvent(char pathID) {
        this.pathID = pathID;
    }

    /**
     * Executes the place totem event logic by placing a totem on the specified path card in the controller and broadcasting the updated game state to all players in the lobby.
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

            controller.placeTotem(player, pathID);

            lobby.broadcast(new GamePacket(controller.gameSnapshot()));
        } catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new ErrorPacket("Failed to execute PlaceTotemEvent: " + e.getMessage()));
        }
    }
}
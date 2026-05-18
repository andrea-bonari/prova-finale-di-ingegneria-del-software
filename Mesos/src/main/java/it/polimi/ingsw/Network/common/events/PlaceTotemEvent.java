package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.GameLobby;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

/**
 * Event sent by the client to request placing a totem on the board.
 */
public class PlaceTotemEvent implements Event {
    private final char pathID;

    public PlaceTotemEvent(char pathID) {
        this.pathID = pathID;
    }

    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        try {
            GameLobby gameLobby = lobby.asGameLobby();
            Controller controller = gameLobby.getController();

            Player player = controller.getPlayer(sender.username());
            if(player == null) {
                connectionManager.sendToPlayer(sender.uuid(),
                        new Packet.ErrorPacket("Player not found in controller"));
                return;
            }

            controller.placeTotem(player, pathID);

            lobby.broadcast(new Packet.GamePacket(controller.gameSnapshot()));
        } catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new Packet.ErrorPacket("Failed to execute PlaceTotemEvent: " + e.getMessage()));
        }
    }
}
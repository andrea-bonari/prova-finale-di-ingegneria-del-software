package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.GameLobby;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

import java.util.Set;

public class TakeCardEvent implements Event {
    private final Set<String> cardIds;

    public TakeCardEvent(Set<String> cardIds) {
        this.cardIds = cardIds;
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

            controller.takeCards(player, cardIds);
            controller.completeAction(player);

            lobby.broadcast(new Packet.GamePacket(controller.gameSnapshot()));
        } catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new Packet.ErrorPacket("Failed to execute TakeCardEvent: " + e.getMessage()));
        }
    }
}
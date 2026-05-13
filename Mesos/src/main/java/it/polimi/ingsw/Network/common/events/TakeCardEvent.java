package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;

import java.util.Set;

public class TakeCardEvent implements Event {
    private final Set<String> cardIds;

    public TakeCardEvent(Set<String> cardIds) {
        this.cardIds = cardIds;
    }

    @Override
    public void execute(Controller controller, ConnectionManager connectionManager, String senderUsername) {
        Player player = controller.getPlayer(senderUsername);

        if(player == null) return;

        try {
            controller.takeCards(player, cardIds);
        } catch (Exception e) {
            connectionManager.sendToPlayer(senderUsername,
                new Packet.ErrorPacket("Failed to take cards: " + e.getMessage()));
            return;
        }

        try {
            controller.completeAction(player);
        } catch (Exception e) {
            connectionManager.sendToPlayer(senderUsername,
                    new Packet.ErrorPacket("Failed to complete action: " + e.getMessage()));
            return;
        }

        connectionManager.broadcast(new Packet.GamePacket(controller.gameSnapshot()));
    }
}
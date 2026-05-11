package it.polimi.ingsw.Network.common.events;

import java.util.Set;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.GamePacket;
import it.polimi.ingsw.Network.server.ConnectionManager;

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
        } catch (Exception _) {
            return;
        }

        try {
            connectionManager.broadcast(new GamePacket(controller.gameSnapshot()));
        } catch (Exception _) { }
    }
}

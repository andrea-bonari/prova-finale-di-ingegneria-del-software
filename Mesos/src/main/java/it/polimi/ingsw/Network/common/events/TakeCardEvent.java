package it.polimi.ingsw.Network.common.events;

import java.util.Set;

import it.polimi.ingsw.Network.Controller;
import it.polimi.ingsw.Network.server.ConnectionManager;

public class TakeCardEvent implements Event {
    private final Set<String> cardIds;

    public TakeCardEvent(Set<String> cardIds) {
        this.cardIds = cardIds;
    }

    @Override
    public void execute(Controller controller, ConnectionManager connectionManager, String senderUsername) {
        // controller.takeCard(senderUsername, cardIds);
    }
}

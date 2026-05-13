package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;

/**
 * Event sent by the client to update ready state in the lobby.
 */
public class ReadyEvent implements Event {
    private final boolean ready;

    public ReadyEvent(boolean ready) {
        this.ready = ready;
    }

    @Override
    public void execute(Controller controller, ConnectionManager connectionManager, String senderUsername) {
        Player player = controller.getPlayer(senderUsername);
        if(player == null) return;

        try {
            controller.setReady(player, ready);
        } catch (Exception _) {
            return;
        }

        try {
            connectionManager.broadcast(new Packet.LobbyPacket(controller.lobbySnapshot()));
        } catch (Exception _) { }
    }
}

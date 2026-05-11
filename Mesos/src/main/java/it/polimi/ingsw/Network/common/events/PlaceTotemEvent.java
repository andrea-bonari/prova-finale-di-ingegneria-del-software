package it.polimi.ingsw.Network.common.events;

import java.rmi.RemoteException;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.GamePacket;
import it.polimi.ingsw.Network.server.ConnectionManager;

/**
 * Event sent by the client to request placing a totem on the board.
 */
public class PlaceTotemEvent implements Event {
    private final int pos;

    public PlaceTotemEvent(int pos) {
        this.pos = pos;
    }

    @Override
    public void execute(Controller controller, ConnectionManager connectionManager, String senderUsername) {
        Player player = controller.getPlayer(senderUsername);

        if(player == null) return;

        try {
            controller.placeTotem(player, pos);
        } catch (Exception _) {
            return;
        }

        try {
            connectionManager.broadcast(new GamePacket(controller.gameSnapshot()));
        } catch (RemoteException _) { }
    }
}
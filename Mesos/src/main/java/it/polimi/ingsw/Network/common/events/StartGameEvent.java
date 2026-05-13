package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Utils.Logger;

/**
 * Event sent by a client to start the game for everyone.
 */
public class StartGameEvent implements Event {
    @Override
    public void execute(Controller controller, ConnectionManager connectionManager, String senderUsername) {
        if(!controller.canStartGame()) {
            connectionManager.sendToPlayer(senderUsername,
                    new Packet.ErrorPacket("Cannot start yet: waiting for all players to be ready."));
            return;
        }

        try {
            controller.requestStartGame();
            Logger.info("Game started");
        } catch (Exception _) {
            connectionManager.sendToPlayer(senderUsername,
                    new Packet.ErrorPacket("Cannot start yet: invalid lobby state."));
            return;
        }

        connectionManager.broadcast(new Packet.GamePacket(controller.gameSnapshot()));
    }
}

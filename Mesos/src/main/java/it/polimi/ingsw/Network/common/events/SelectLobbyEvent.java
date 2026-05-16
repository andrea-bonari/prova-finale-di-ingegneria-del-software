package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

public class SelectLobbyEvent implements Event {
    public final String selectedLobbyId;

    public SelectLobbyEvent(String selectedLobbyId) {
        this.selectedLobbyId = selectedLobbyId;
    }

    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        try {
            connectionManager.addPlayerToLobby(sender.uuid(), selectedLobbyId);
        } catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new Packet.ErrorPacket("Failed to select lobby: " + e.getMessage()));
            return;
        }

        connectionManager.sendToPlayer(sender.uuid(), new Packet.AckPacket());
    }
}

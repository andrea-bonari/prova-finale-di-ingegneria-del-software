package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Network.common.packets.InitLobbyPacket;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

public class RequestLobbyListEvent implements Event {
    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        connectionManager.sendToPlayer(sender.uuid(), new InitLobbyPacket(connectionManager.getAvailableLobbies(), sender.uuid()));
    }
}
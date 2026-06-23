package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Network.common.packets.LobbyListPacket;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

/**
 * Event sent by the client to request the list of available lobbies from the server.
 */
public class RequestLobbyListEvent implements Event {
    /**
     * Executes the request lobby list event logic by sending the list of available lobbies back to the requesting client.
     * 
     * @param connectionManager the server's connection manager, for sending responses or broadcasting
     * @param lobby the lobby context in which the event is executed
     * @param sender the unique identifier of the player who sent the event
     */
    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        connectionManager.sendToPlayer(sender.uuid(), new LobbyListPacket(connectionManager.lobbiesStatus()));
    }
}
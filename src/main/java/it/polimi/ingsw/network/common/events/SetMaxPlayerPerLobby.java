package it.polimi.ingsw.network.common.events;

import it.polimi.ingsw.network.common.packets.ErrorPacket;
import it.polimi.ingsw.network.common.packets.LobbyStatusPacket;
import it.polimi.ingsw.network.server.ConnectionManager;
import it.polimi.ingsw.network.server.lobby.GameLobby;
import it.polimi.ingsw.network.server.lobby.Lobby;

/**
 * Event sent by the client to set the maximum number of players allowed in a game lobby. This event is typically used when creating a new lobby or modifying an existing one.
 */
public class SetMaxPlayerPerLobby implements Event {

    private final int maxPlayers;

    /**
     * Constructs a new SetMaxPlayerPerLobby event with the specified maximum number of players.
     *
     * @param maxPlayers the maximum number of players allowed in the lobby
     */
    public SetMaxPlayerPerLobby(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    /**
     * Executes the set max players per lobby event logic by updating the maximum number of players in the game lobby and broadcasting the updated lobby status to all players. If an error occurs, an error packet is sent back to the requesting client.
     *
     * @param connectionManager the server's connection manager, for sending responses or broadcasting
     * @param lobby             the lobby context in which the event is executed
     * @param sender            the unique identifier of the player who sent the event
     */
    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        try {
            GameLobby gameLobby = lobby.asGameLobby();
            gameLobby.getController().setMaxPlayers(maxPlayers);

            gameLobby.broadcast(new LobbyStatusPacket(gameLobby.getStatus()));
        } catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new ErrorPacket("Failed to set max players: " + e.getMessage()));
        }
    }
}

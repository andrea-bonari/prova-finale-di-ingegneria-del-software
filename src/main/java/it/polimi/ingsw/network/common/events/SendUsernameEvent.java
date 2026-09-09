package it.polimi.ingsw.network.common.events;

import it.polimi.ingsw.network.common.packets.ErrorPacket;
import it.polimi.ingsw.network.common.packets.InitLobbyPacket;
import it.polimi.ingsw.network.server.ConnectionManager;
import it.polimi.ingsw.network.server.lobby.GameLobby;
import it.polimi.ingsw.network.server.lobby.Lobby;

/**
 * Event sent by the client to register a username with the server. This event handles both new user registration and reconnection of previously disconnected players.
 */
public class SendUsernameEvent implements Event {
    public final String username;

    /**
     * Constructs a new SendUsernameEvent with the specified username.
     *
     * @param username the username to register
     */
    public SendUsernameEvent(String username) {
        this.username = username;
    }

    /**
     * Executes the send username event logic by validating the username, checking for reconnections or duplicate usernames, and either registering the new username or sending an error packet back to the client.
     *
     * @param connectionManager the server's connection manager, for sending responses or broadcasting
     * @param lobby             the lobby context in which the event is executed
     * @param sender            the unique identifier of the player who sent the event
     */
    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        try {
            //Input validation
            if (username == null || username.isBlank()) {
                connectionManager.sendToPlayer(sender.uuid(),
                        new ErrorPacket("Username cannot be empty."));
                return;
            }

            //Reconnection or duplicate username
            if (connectionManager.hasPlayer(username)) {
                GameLobby lobbyTmp = connectionManager.getPlayerLobby(username);

                //RECONNECT: disconnected player already in a game
                if (lobbyTmp != null && lobbyTmp.getController().hasGameStarted() && lobbyTmp.getController().getPlayer(username) != null) {
                    connectionManager.reconnectRemap(username, lobbyTmp, sender.uuid());
                    return;
                }

                //Username already exist
                connectionManager.sendToPlayer(sender.uuid(), new ErrorPacket("Username already taken."));
                return;
            }

            //Natural flow (registration and lobby packet)
            connectionManager.setUsername(sender.uuid(), this.username);
            connectionManager.sendToPlayer(sender.uuid(), new InitLobbyPacket(connectionManager.lobbiesStatus(), sender.uuid(), false));
        } catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new ErrorPacket("Failed to register username: " + e.getMessage()));
        }
    }
}

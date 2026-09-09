package it.polimi.ingsw.network.common.events;

import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.common.packets.*;
import it.polimi.ingsw.network.server.ConnectionManager;
import it.polimi.ingsw.network.server.lobby.GameLobby;
import it.polimi.ingsw.network.server.lobby.Lobby;

/**
 * Event sent by the client to select a lobby, either joining an existing one or creating a new one.
 */
public class SelectLobbyEvent implements Event {
    public final String selectedLobbyId;
    public final int maxPlayers;

    /**
     * Constructs a new SelectLobbyEvent with the specified lobby identifier and maximum number of players.
     *
     * @param selectedLobbyId the identifier of the lobby to select
     * @param maxPlayers      the maximum number of players for the lobby; if 0, it indicates joining an existing lobby
     */
    public SelectLobbyEvent(String selectedLobbyId, int maxPlayers) {
        this.selectedLobbyId = selectedLobbyId;
        this.maxPlayers = maxPlayers;
    }

    /**
     * Executes the select lobby event logic by either creating a new lobby or joining an existing one, adding the player to the lobby, and broadcasting the updated lobby state to all players.
     *
     * @param connectionManager the server's connection manager, for sending responses or broadcasting
     * @param lobby             the lobby context in which the event is executed
     * @param sender            the unique identifier of the player who sent the event
     */
    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        try {
            String playerUsername = connectionManager.getUsername(sender.uuid());
            GameLobby gameLobby = connectionManager.getGameLobby(selectedLobbyId);

            //new lobby
            if (gameLobby == null && maxPlayers != 0)
                gameLobby = connectionManager.createNewLobby(selectedLobbyId, maxPlayers);
            else { //existing lobby
                if (gameLobby.getPlayerCount() >= gameLobby.getController().getMaxPlayers()) {
                    connectionManager.sendToPlayer(sender.uuid(), new InitLobbyPacket(connectionManager.lobbiesStatus(), sender.uuid(), true));
                    return;
                }
            }

            //adding player to the lobby
            connectionManager.addPlayerToLobby(sender.uuid(), selectedLobbyId, playerUsername);
            gameLobby.getController().addPlayer(new Player(sender.uuid().toString(), playerUsername));

            connectionManager.sendToPlayer(sender.uuid(), new LobbySelectedPacket());

            //game start or lobby state
            if (gameLobby.getController().canStartGame()) {
                gameLobby.getController().requestStartGame();
                gameLobby.broadcast(new GamePacket(gameLobby.getController().gameSnapshot()));
            } else
                gameLobby.broadcast(new LobbyStatusPacket(gameLobby.getStatus()));

        } catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new ErrorPacket("Failed to select lobby: " + e.getMessage()));
            return;
        }
    }
}
package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Network.common.packets.ErrorPacket;
import it.polimi.ingsw.Network.common.packets.LobbyStatusPacket;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.GameLobby;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

public class SetMaxPlayerPerLobby implements Event {

    private final int maxPlayers;

    public SetMaxPlayerPerLobby(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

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

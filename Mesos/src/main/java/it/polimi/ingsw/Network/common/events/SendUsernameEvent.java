package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.GameLobby;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

public class SendUsernameEvent implements Event {
    public final String username;

    public SendUsernameEvent(String username) {
        this.username = username;
    }

    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        try {
            GameLobby gameLobby = lobby.asGameLobby();
            Controller controller = gameLobby.getController();

            if(username == null || username.isBlank()) {
                connectionManager.sendToPlayer(sender.uuid(),
                        new Packet.ErrorPacket("Username cannot be empty"));
                return;
            }

            controller.addPlayer(new Player(sender.uuid().toString(), username));
            gameLobby.registerPlayer(sender.username(), packet -> connectionManager.sendToPlayer(sender.uuid(), packet));

            if(controller.canStartGame()) {
                controller.startGame();
                gameLobby.broadcast(new Packet.GamePacket(controller.gameSnapshot()));
            } else {
                gameLobby.broadcast(new Packet.LobbyStatusPacket(controller.lobbyStatusSnapshot()));
            }
        } catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new Packet.ErrorPacket("Failed to register username: " + e.getMessage()));
        }
    }
}

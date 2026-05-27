package it.polimi.ingsw.Network.common.events;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.DTOs.DatabaseDTO;
import it.polimi.ingsw.Database.Database;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.DBPacket;
import it.polimi.ingsw.Network.common.packets.EndGamePacket;
import it.polimi.ingsw.Network.common.packets.ErrorPacket;
import it.polimi.ingsw.Network.common.packets.GamePacket;
import it.polimi.ingsw.Network.server.ConnectionManager;
import it.polimi.ingsw.Network.server.Lobby.GameLobby;
import it.polimi.ingsw.Network.server.Lobby.Lobby;

import java.util.List;

public class TakeCardEvent implements Event {
    private final List<String> cardIds;

    public TakeCardEvent(List<String> cardIds) {
        this.cardIds = cardIds;
    }

    @Override
    public void execute(ConnectionManager connectionManager, Lobby lobby, EventSender sender) {
        try {
            GameLobby gameLobby = lobby.asGameLobby();
            Controller controller = gameLobby.getController();

            Player player = controller.getPlayer(sender.username());

            if(player == null) {
                connectionManager.sendToPlayer(sender.uuid(),
                        new ErrorPacket("Player not found in controller"));
                return;
            }

            controller.takeCards(player, cardIds);

			if(controller.isGameOver())
            {
                lobby.broadcast(new EndGamePacket(controller.leaderBoardDTO()));
                lobby.broadcast(new DBPacket(new DatabaseDTO(Database.getInstance().getLeaderBoard(lobby.getPlayerCount())))); // This looks like SPASS
            } else                                                                                                             // APPROVED BY ACHILLE FRIGERI
            	lobby.broadcast(new GamePacket(controller.gameSnapshot()));

        } catch (Exception e) {
            connectionManager.sendToPlayer(sender.uuid(),
                    new ErrorPacket("Failed to execute TakeCardEvent: " + e.getMessage()));
        }
    }
}
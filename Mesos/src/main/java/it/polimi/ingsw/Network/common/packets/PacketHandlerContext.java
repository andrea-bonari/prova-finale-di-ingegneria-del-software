package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.DatabaseDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LeaderBoardDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.Network.client.Session;

import java.util.List;
import java.util.UUID;

public interface PacketHandlerContext {

    Session getSession();
    void askLobbySelection(List<String> lobbies, UUID id);
    void updateLobbyStatus(LobbyStatusDTO dto);
    void onGameUpdate(GameDTO dto);
    void showError(String error);
    void onEndGame(LeaderBoardDTO dto);
    void sendLeaderBoard(DatabaseDTO dto);
}

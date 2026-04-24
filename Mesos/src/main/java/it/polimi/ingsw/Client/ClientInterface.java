package it.polimi.ingsw.Client;

import it.polimi.ingsw.Model.Player;

public interface ClientInterface {

    void onBoardUpdate(/* probabilmente gli passiamo un DTO */) throws Exception;
    void onPlayerUpdate(/* probabilmente gli passiamo un DTO */) throws Exception;
    void onGameStart() throws Exception;
    void onGameEnd() throws Exception;

}

package it.polimi.ingsw.Server;

import it.polimi.ingsw.Model.Player;

public interface ServerInterface {

    void placeTotem() throws Exception;
    void pickUpperRowCard() throws Exception;
    void pickLowerRowCard() throws Exception;
    void addPlayer(Player player) throws Exception;
    void removePlayer(Player player) throws Exception;

}

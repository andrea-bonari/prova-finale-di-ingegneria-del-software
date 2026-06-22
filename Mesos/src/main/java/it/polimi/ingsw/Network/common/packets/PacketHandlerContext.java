package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.Client.ClientController;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.View.ViewInterface;

public interface PacketHandlerContext {

    Session getSession();
	ViewInterface getView();
	ClientController getClientController();

	Player getLocalPlayer();
	void setLocalPlayer(Player player);

	String getPendingUsername();
	void setInUsernamePhase(boolean active);
	boolean isInUsernamePhase();

	void setLobbySelectionActive(boolean active);
	Runnable getPendingAction();

	void setLastGameState(GameDTO dto);
	void updateLocalPlayer(GameDTO dto);
	boolean isMyTurn();
	void executeCurrentTurnAction();
	void clearPendingAction();
}

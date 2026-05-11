package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.LobbyDTO;
import it.polimi.ingsw.View.ViewInterface;

/**
 * Packet carrying lobby information for clients.
 */
public class LobbyPacket implements Packet {
    private final LobbyDTO lobby;

    public LobbyPacket(LobbyDTO lobby) {
        this.lobby = lobby;
    }

    public LobbyDTO getLobby() {
        return lobby;
    }

    @Override
    public void execute(ViewInterface handler) {
        handler.showLobby(lobby);
    }
}

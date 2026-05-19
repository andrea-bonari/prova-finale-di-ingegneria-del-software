package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.DTOs.WinnersDTO;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

/**
 * Marker interface for network packets exchanged between client and server.
 */
public interface Packet extends Serializable {
    void execute(PacketHandlerContext context);
}

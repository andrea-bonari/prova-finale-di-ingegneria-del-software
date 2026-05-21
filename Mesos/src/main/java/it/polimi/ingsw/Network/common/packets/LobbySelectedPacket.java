package it.polimi.ingsw.Network.common.packets;

import java.io.Serializable;

public class LobbySelectedPacket implements Packet {

    private final boolean requireSetPlayers;

    public LobbySelectedPacket(boolean requireSetPlayers) {
        this.requireSetPlayers = requireSetPlayers;
    }

    @Override
    public void execute(PacketHandlerContext context) {}

}

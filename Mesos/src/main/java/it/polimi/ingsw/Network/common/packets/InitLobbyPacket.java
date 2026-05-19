package it.polimi.ingsw.Network.common.packets;

import java.util.List;
import java.util.UUID;

public class InitLobbyPacket implements Packet {

    private final List<String> lobbies;
    private final UUID id;


    public InitLobbyPacket(List<String> lobbies, UUID id) {
        this.lobbies = lobbies;
        this.id = id;
    }

    @Override
    public void execute(PacketHandlerContext context) {
        context.askLobbySelection(lobbies, id);
    }

}

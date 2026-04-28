package it.polimi.ingsw.Network.common.packets;

import java.io.Serializable;

public class GamePacket implements Packet {
    private final Serializable dto;

    public GamePacket(Serializable dto) {
        this.dto = dto;
    }

    public Serializable getDto() {
        return dto;
    }
}

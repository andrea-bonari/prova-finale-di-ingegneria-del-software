package it.polimi.ingsw.Network.common.packets;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class GamePacket extends UnicastRemoteObject implements Packet {
    private final Serializable dto;

    public GamePacket(Serializable dto) throws RemoteException {
        this.dto = dto;
    }

    public Serializable getDto() {
        return dto;
    }
}

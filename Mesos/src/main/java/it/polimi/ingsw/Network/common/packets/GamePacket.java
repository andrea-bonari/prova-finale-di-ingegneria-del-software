package it.polimi.ingsw.Network.common.packets;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Packet carrying a serializable DTO from server to client.
 */
public class GamePacket extends UnicastRemoteObject implements Packet {
    private final Serializable dto;

    /**
     * Wraps the provided DTO for transport.
     *
     * @param dto serializable data transfer object
     * @throws RemoteException when RMI export fails
     */
    public GamePacket(Serializable dto) throws RemoteException {
        this.dto = dto;
    }

    /**
     * Returns the wrapped DTO.
     *
     * @return payload DTO
     */
    public Serializable getDto() {
        return dto;
    }
}

package it.polimi.ingsw.Network.common.packets;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.View.ViewInterface;

/**
 * Packet carrying a serializable DTO from server to client.
 */
public class GamePacket extends UnicastRemoteObject implements Packet {
    private final GameDTO dto;

    /**
     * Wraps the provided DTO for transport.
     *
     * @param dto serializable data transfer object
     * @throws RemoteException when RMI export fails
     */
    public GamePacket(GameDTO dto) throws RemoteException {
        this.dto = dto;
    }

    /**
     * Returns the wrapped DTO.
     *
     * @return payload DTO
     */
    public GameDTO getDto() {
        return dto;
    }

    @Override
    public void execute(ViewInterface handler) {
        handler.update(dto);
    }
}

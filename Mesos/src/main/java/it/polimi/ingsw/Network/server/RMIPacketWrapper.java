package it.polimi.ingsw.Network.server;

import it.polimi.ingsw.Network.common.packets.Packet;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Remote callback used by the server to deliver packets to an RMI client.
 */
public interface RMIPacketWrapper extends Remote {
    /**
     * Handles an incoming packet from the server.
     *
     * @param packet packet to handle
     * @throws RemoteException when the remote call fails
     */
    void handlePacket(Packet packet) throws RemoteException;
}

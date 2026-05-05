package it.polimi.ingsw.Network.server;

import it.polimi.ingsw.Network.common.packets.Packet;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RMIPacketWrapper extends Remote {
    void handlePacket(Packet packet) throws RemoteException;
}

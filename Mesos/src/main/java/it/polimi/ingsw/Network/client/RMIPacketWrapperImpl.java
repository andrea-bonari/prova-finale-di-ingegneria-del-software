package it.polimi.ingsw.Network.client;

import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.RMIPacketWrapper;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.function.Consumer;

/**
 * RMI callback implementation used by the server to push packets to the client.
 */
public class RMIPacketWrapperImpl extends UnicastRemoteObject implements RMIPacketWrapper {
    private final Consumer<Packet> packetHandler;

    /**
     * Creates a wrapper delegating packets to the provided handler.
     *
     * @param packetHandler consumer called for each packet
     * @throws RemoteException when RMI export fails
     */
    public RMIPacketWrapperImpl(Consumer<Packet> packetHandler) throws RemoteException {
        this.packetHandler = packetHandler;
    }

    /**
     * Receives a packet from the server via RMI.
     *
     * @param packet packet to dispatch
     * @throws RemoteException when the RMI call fails
     */
    @Override
    public void handlePacket(Packet packet) throws RemoteException {
        packetHandler.accept(packet);
    }
}

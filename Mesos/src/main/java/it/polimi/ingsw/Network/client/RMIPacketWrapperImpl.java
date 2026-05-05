package it.polimi.ingsw.Network.client;

import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.RMIPacketWrapper;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.function.Consumer;

public class RMIPacketWrapperImpl extends UnicastRemoteObject implements RMIPacketWrapper {
    private final Consumer<Packet> packetHandler;

    public RMIPacketWrapperImpl(Consumer<Packet> packetHandler) throws RemoteException {
        this.packetHandler = packetHandler;
    }

    @Override
    public void handlePacket(Packet packet) throws RemoteException {
        packetHandler.accept(packet);
    }
}

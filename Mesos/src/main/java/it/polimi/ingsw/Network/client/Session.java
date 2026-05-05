package it.polimi.ingsw.Network.client;

import it.polimi.ingsw.Network.common.events.Event;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Session extends Remote {
    void sendEvent(Event event) throws RemoteException;

    void disconnect() throws InterruptedException, RemoteException;

    Boolean isConnected() throws RemoteException;

    String getUsername() throws RemoteException;
}

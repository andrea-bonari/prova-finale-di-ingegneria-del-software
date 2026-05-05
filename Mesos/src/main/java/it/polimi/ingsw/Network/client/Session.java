package it.polimi.ingsw.Network.client;

import it.polimi.ingsw.Network.common.events.Event;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Client-side session abstraction for sending events to the server and receiving packets.
 *
 * <p>Socket and RMI implementations expose the same contract to the UI layer.</p>
 */
public interface Session extends Remote {
    /**
     * Sends an event to the server for execution.
     *
     * @param event event to send
     * @throws RemoteException when the remote transport fails
     */
    void sendEvent(Event event) throws RemoteException;

    /**
     * Closes the session and releases related resources.
     *
     * @throws InterruptedException if the shutdown is interrupted
     * @throws RemoteException when the remote transport fails
     */
    void disconnect() throws InterruptedException, RemoteException;

    /**
     * Checks whether the session is still connected.
     *
     * @return true if connected, false otherwise
     * @throws RemoteException when the remote transport fails
     */
    Boolean isConnected() throws RemoteException;

    /**
     * Returns the username associated with this session.
     *
     * @return session username
     * @throws RemoteException when the remote transport fails
     */
    String getUsername() throws RemoteException;
}

package it.polimi.ingsw.Network.client;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Set;

/**
 * Client-side session abstraction for sending events to the server and receiving packets.
 *
 * <p>Socket and RMI implementations expose the same contract to the UI layer.</p>
 */
public interface Session extends Remote {
    /**
     * Sends a ping to the server to check connectivity.
     * 
     * @throws RemoteException
     */
    void sendPing() throws RemoteException;

    /**
     * Requests the server to place a totem on the specified position.
     * 
     * @param pos
     * @throws RemoteException
     */
    void placeTotem(int pos) throws RemoteException;

    /**
     * Requests the server to take the specified cards from the market.
     * 
     * @param cardIds
     * @throws RemoteException
     */
    void takeCard(Set<String> cardIds) throws RemoteException;

    /**
     * Updates the player's lobby ready state.
     *
     * @param ready readiness state
     * @throws RemoteException
     */
    void setReady(boolean ready) throws RemoteException;

    /**
     * Requests to start the game from the lobby.
     *
     * @throws RemoteException
     */
    void startGame() throws RemoteException;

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

package it.polimi.ingsw.network.client;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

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
     * Requests the server to place a totem on the specified path card.
     *
     * @param pathID
     * @throws RemoteException
     */
    void placeTotem(char pathID) throws RemoteException;

    /**
     * Requests the server to take the specified cards from the market.
     *
     * @param cardIds
     * @throws RemoteException
     */
    void takeCard(List<String> cardIds) throws RemoteException;

    /**
     * Closes the session and releases related resources.
     *
     * @throws InterruptedException if the shutdown is interrupted
     * @throws RemoteException      when the remote transport fails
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
     * Sets the username for the session.
     *
     * @param username the username to set
     * @throws RemoteException when the remote transport fails
     */
    void setUsername(String username) throws RemoteException;

    /**
     * Sets the lobby for the session.
     *
     * @param lobbyId    the lobby identifier
     * @param maxPlayers the maximum number of players in the lobby
     * @throws RemoteException when the remote transport fails
     */
    void setLobby(String lobbyId, int maxPlayers) throws RemoteException;

    /**
     * Requests the list of available lobbies from the server.
     *
     * @throws RemoteException when the remote transport fails
     */
    void requestLobbyList() throws RemoteException;
}

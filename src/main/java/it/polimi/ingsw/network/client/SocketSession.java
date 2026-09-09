package it.polimi.ingsw.network.client;

import it.polimi.ingsw.network.common.events.*;
import it.polimi.ingsw.network.common.packets.Packet;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.List;
import java.util.function.Consumer;

/**
 * Socket-based implementation of {@link Session} using Java object streams.
 */
public class SocketSession implements Session, AutoCloseable {
    private final Socket socket;
    private final ObjectInputStream inStream;
    private final ObjectOutputStream outStream;
    private Thread socketThread;

    /**
     * Opens a socket, performs the username handshake, and starts the receive loop.
     *
     * @param ip       server address
     * @param port     server port
     * @param callback handler invoked for each incoming packet
     * @throws Exception when the connection or stream setup fails
     */
    protected SocketSession(String ip, int port, Consumer<Packet> callback) throws Exception {
        socket = new Socket(ip, port);
        outStream = new ObjectOutputStream(socket.getOutputStream());
        outStream.flush();
        inStream = new ObjectInputStream(socket.getInputStream());

        socketThread = new Thread(() -> {
            try {
                while (!socket.isClosed()) {
                    Packet packet = (Packet) inStream.readObject();
                    callback.accept(packet);
                }
            } catch (Exception _) {
                closeSilently();
            }
        });

        socketThread.start();
    }

    /**
     * Sends an event to the server.
     *
     * @param event the event to send
     */
    private synchronized void sendEvent(Event event) {
        try {
            outStream.writeObject(event);
            outStream.flush();
        } catch (Exception _) {
        }
    }

    /**
     * Closes the session and releases related resources.
     *
     * @throws InterruptedException if the shutdown is interrupted
     */
    @Override
    public synchronized void disconnect() throws InterruptedException {
        try {
            outStream.flush();
            outStream.close();
        } catch (Exception _) {
        }

        try {
            inStream.close();
        } catch (Exception _) {
        }

        try {
            socket.close();
            socket.shutdownInput();
        } catch (Exception _) {
        }

        if (socketThread != null) {
            socketThread.join();
        }
    }

    /**
     * Closes the socket and streams without throwing exceptions.
     */
    private void closeSilently() {
        try {
            outStream.close();
        } catch (Exception _) {
        }

        try {
            inStream.close();
        } catch (Exception _) {
        }

        try {
            socket.close();
        } catch (Exception _) {
        }
    }

    /**
     * Checks whether the session is still connected.
     *
     * @return true if connected, false otherwise
     */
    @Override
    public synchronized Boolean isConnected() {
        return !socket.isClosed();
    }

    /**
     * Alias for {@link #disconnect()} to support try-with-resources.
     *
     * @throws Exception if shutdown fails
     */
    @Override
    public void close() throws Exception {
        disconnect();
    }

    /**
     * Sends a ping event to the server to check connectivity.
     *
     * @throws RemoteException when the remote transport fails
     */
    @Override
    public void sendPing() throws RemoteException {
        sendEvent(new PingEvent());
    }

    /**
     * Requests the server to place a totem on the specified path card.
     *
     * @param pathID the identifier of the path card
     * @throws RemoteException when the remote transport fails
     */
    @Override
    public void placeTotem(char pathID) throws RemoteException {
        sendEvent(new PlaceTotemEvent(pathID));
    }

    /**
     * Requests the server to take the specified cards from the market.
     *
     * @param cardIds the identifiers of the cards to take
     * @throws RemoteException when the remote transport fails
     */
    @Override
    public void takeCard(List<String> cardIds) throws RemoteException {
        sendEvent(new TakeCardEvent(cardIds));
    }

    /**
     * Sets the username for the session.
     *
     * @param username the username to set
     * @throws RemoteException when the remote transport fails
     */
    @Override
    public void setUsername(String username) throws RemoteException {
        sendEvent(new SendUsernameEvent(username));
    }

    /**
     * Sets the lobby for the session.
     *
     * @param lobbyId    the lobby identifier
     * @param maxPlayers the maximum number of players in the lobby
     * @throws RemoteException when the remote transport fails
     */
    @Override
    public void setLobby(String lobbyId, int maxPlayers) throws RemoteException {
        sendEvent(new SelectLobbyEvent(lobbyId, maxPlayers));
    }

    /**
     * Requests the list of available lobbies from the server.
     *
     * @throws RemoteException when the remote transport fails
     */
    @Override
    public void requestLobbyList() throws RemoteException {
        sendEvent(new RequestLobbyListEvent());
    }
}

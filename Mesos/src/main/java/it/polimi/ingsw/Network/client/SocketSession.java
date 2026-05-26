package it.polimi.ingsw.Network.client;

import it.polimi.ingsw.Network.common.events.*;
import it.polimi.ingsw.Network.common.packets.Packet;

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
     * @param ip server address
     * @param port server port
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

    private synchronized void sendEvent(Event event) {
        try {
            outStream.writeObject(event);
            outStream.flush();
        } catch (Exception _) { }
    }

    @Override
    public synchronized void disconnect() throws InterruptedException {
        try {
            outStream.flush();
            outStream.close();
        } catch (Exception _) { }

        try {
            inStream.close();
        } catch (Exception _) { }

        try {
            socket.close();
            socket.shutdownInput();
        } catch (Exception _) { }

        if (socketThread != null) {
            socketThread.join();
        }
    }

    private void closeSilently() {
        try {
            outStream.close();
        } catch (Exception _) { }

        try {
            inStream.close();
        } catch (Exception _) { }

        try {
            socket.close();
        } catch (Exception _) { }
    }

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

    @Override
    public void sendPing() throws RemoteException {
        sendEvent(new PingEvent());
    }

    @Override
    public void placeTotem(char pathID) throws RemoteException {
        sendEvent(new PlaceTotemEvent(pathID));
    }

    @Override
    public void takeCard(List<String> cardIds) throws RemoteException {
        sendEvent(new TakeCardEvent(cardIds));
    }

    @Override
    public void setUsername(String username) throws RemoteException {
        sendEvent(new SendUsernameEvent(username));
    }

    @Override
    public void setLobby(String lobbyId, int maxPlayers) throws RemoteException {
        sendEvent(new SelectLobbyEvent(lobbyId, maxPlayers));
    }

    @Override
    public void requestLobbyList() throws RemoteException {
        sendEvent(new RequestLobbyListEvent());
    }
}

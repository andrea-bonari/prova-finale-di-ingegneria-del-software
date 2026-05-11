package it.polimi.ingsw.Network.client;

import it.polimi.ingsw.Network.common.events.Event;
import it.polimi.ingsw.Network.common.events.PingEvent;
import it.polimi.ingsw.Network.common.events.PlaceTotemEvent;
import it.polimi.ingsw.Network.common.events.ReadyEvent;
import it.polimi.ingsw.Network.common.events.StartGameEvent;
import it.polimi.ingsw.Network.common.events.TakeCardEvent;
import it.polimi.ingsw.Network.common.packets.Packet;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Socket-based implementation of {@link Session} using Java object streams.
 */
public class SocketSession implements Session, AutoCloseable {
    private final Socket socket;
    private final ObjectInputStream inStream;
    private final ObjectOutputStream outStream;
    private Thread socketThread;

    private final String username;

    /**
     * Opens a socket, performs the username handshake, and starts the receive loop.
     *
     * @param ip server address
     * @param port server port
     * @param username client username
     * @param callback handler invoked for each incoming packet
     * @throws Exception when the connection or stream setup fails
     */
    protected SocketSession(String ip, int port, String username, Consumer<Packet> callback) throws Exception {
        this.username = username;

        socket = new Socket(ip, port);
        outStream = new ObjectOutputStream(socket.getOutputStream());
        outStream.flush();
        inStream = new ObjectInputStream(socket.getInputStream());

        outStream.writeObject(username);
        outStream.flush();

        String serverUsername = (String) inStream.readObject();
        if (serverUsername == null || serverUsername.isBlank() || !serverUsername.equals(username)) {
            socket.close();
            return;
        }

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

    @Override
    public String getUsername() {
        return username;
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
    public void placeTotem(int pos) throws RemoteException {
        sendEvent(new PlaceTotemEvent(pos));
    }

    @Override
    public void takeCard(Set<String> cardIds) throws RemoteException {
        sendEvent(new TakeCardEvent(cardIds));
    }

    @Override
    public void setReady(boolean ready) throws RemoteException {
        sendEvent(new ReadyEvent(ready));
    }

    @Override
    public void startGame() throws RemoteException {
        sendEvent(new StartGameEvent());
    }
}

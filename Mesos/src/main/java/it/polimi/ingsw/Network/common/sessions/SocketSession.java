package it.polimi.ingsw.Network.common.sessions;

import it.polimi.ingsw.Network.common.Event;
import it.polimi.ingsw.Network.common.packets.Packet;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;
import java.net.SocketException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class SocketSession implements Session{
    private final Socket socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream in;

    private final AtomicBoolean closed = new AtomicBoolean(false);
    private volatile boolean listening = false;
    
    private volatile Thread listenerThread;
    private volatile Consumer<Packet> packetHandler;
    private volatile Consumer<Event> eventHandler;
    private volatile Runnable onClose;

    private volatile String playerId;

    public SocketSession(Socket socket) throws IOException {
        this.socket = Objects.requireNonNull(socket, "socket");
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in = new ObjectInputStream(socket.getInputStream());
    }

    public synchronized void startListening() {
        if (listening) {
            return;
        }
        listening = true;
        listenerThread = new Thread(this::listenLoop, "socket-session-listener");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    @Override
    public void send(Serializable payload) {
        if (closed.get()) {
            return;
        }
        try {
            synchronized (out) {
                out.writeObject(payload);
                out.flush();
            }
        } catch (IOException e) {
            close();
        }
    }

    @Override
    public void onReceive(Consumer<Packet> handler) {
        this.packetHandler = handler;
    }

    public void onReceiveEvent(Consumer<Event> handler) {
        this.eventHandler = handler;
    }

    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        
        listening = false;
        Runnable closeHook = onClose;

        if (closeHook != null) {
            closeHook.run();
        }

        try {
            in.close();
            out.close();
            socket.close();
        } catch (IOException ignored) { }
    }

    private void listenLoop() {
        try {
            while (!closed.get()) {
                Object incoming = in.readObject();

                if (incoming instanceof Packet packet) {
                    Consumer<Packet> handler = packetHandler;
                    if (handler != null) {
                        handler.accept(packet);
                    }
                } else if (incoming instanceof Event event) {
                    Consumer<Event> handler = eventHandler;
                    if (handler != null) {
                        handler.accept(event);
                    }
                }
            }
        } catch (EOFException | SocketException e) {
            // Connection closed by peer.
        } catch (IOException | ClassNotFoundException e) {
            // Ignore and close session.
        } finally {
            close();
        }
    }

    @Override
    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    @Override
    public String getPlayerId() {
        return playerId;
    }
}

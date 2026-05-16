package it.polimi.ingsw.Network.server.connectors;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Network.common.events.Event;
import it.polimi.ingsw.Network.server.ConnectionManager;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Accepts incoming socket connections and dispatches events to the controller.
 */
public class SocketConnector extends Thread implements AutoCloseable {
    private final ServerSocket serverSocket;
    private final ConnectionManager connectionManager;
    private final ExecutorService threadPool;
    private final Set<Socket> clientSockets;

    /**
     * Creates a socket listener bound to the given port.
     *
     * @param port server port
     * @param connectionManager connection registry
     * @param controller game controller used by events
     * @throws IOException when binding fails
     */
    public SocketConnector(int port, ConnectionManager connectionManager) throws IOException {
        this.serverSocket = new ServerSocket(port);
        this.connectionManager = connectionManager;
        this.threadPool = Executors.newCachedThreadPool();
        this.clientSockets = ConcurrentHashMap.newKeySet();
    }

    /**
     * Main accept loop handling client connections.
     */
    public void run() {
        try {
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                clientSockets.add(socket);

                threadPool.submit(() -> {
                    UUID uuid = null;

                    try {
                        ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                        out.flush();

                        ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                        uuid = connectionManager.registerNewPlayer(packet -> {
                            try {
                                synchronized (out) {
                                    out.writeObject(packet);
                                    out.flush();
                                }
                            } catch (Exception _) { }
                        });

                        out.writeObject(uuid);
                        out.flush();

                        Event event;
                        while ((event = (Event) in.readObject()) != null) {
                            connectionManager.handleEvent(uuid, event);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        connectionManager.removePlayer(uuid);
                        clientSockets.remove(socket);
                        try { socket.close(); } catch (IOException _) {}
                    }
                });
            }
        } catch (Exception _) { }
    }

    /**
     * Stops accepting new connections and shuts down worker threads.
     */
    public void close() throws Exception {
        try {
            serverSocket.close();
        } catch (IOException _) { }

        for (Socket socket : clientSockets) {
            try {
                try {
                    socket.shutdownOutput();
                } catch (IOException _) { }
                try {
                    socket.shutdownInput();
                } catch (IOException _) { }
                socket.close();
            } catch (IOException _) { }
        }

        threadPool.shutdownNow();
        interrupt();
    }
}

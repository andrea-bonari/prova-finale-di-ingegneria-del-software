package it.polimi.ingsw.Network.server.connectors;

import it.polimi.ingsw.Network.Controller;
import it.polimi.ingsw.Network.common.events.Event;
import it.polimi.ingsw.Network.server.ConnectionManager;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SocketConnector extends Thread {
    private final ServerSocket serverSocket;
    private final ConnectionManager connectionManager;
    private final Controller controller;
    private final ExecutorService threadPool;

    public SocketConnector(int port, ConnectionManager connectionManager, Controller controller) throws IOException {
        this.serverSocket = new ServerSocket(port);
        this.connectionManager = connectionManager;
        this.controller = controller;
        this.threadPool = Executors.newCachedThreadPool();
    }

    public void run() {
        try {
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();

                threadPool.submit(() -> {
                    String username = "";

                    try {
                        ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                        out.flush();

                        ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                        username = (String)in.readObject();
                        if (username == null || username.isBlank() || connectionManager.hasPlayer(username)) {
                            out.writeObject(null);
                            out.flush();
                            return;
                        }

                        out.writeObject(username);
                        out.flush();

                        connectionManager.registerPlayer(username, packet -> {
                            try {
                                synchronized (out) {
                                    out.writeObject(packet);
                                    out.flush();
                                }
                            } catch (Exception _) { }
                        });

                        Event event;
                        while ((event = (Event) in.readObject()) != null) {
                            synchronized (controller) {
                                event.execute(controller, connectionManager, username);
                            }
                        }
                    } catch (Exception _) {
                    } finally {
                        connectionManager.removePlayer(username);
                        try { socket.close(); } catch (IOException ignored) {}
                    }
                });
            }
        } catch (Exception _) { }
    }
}

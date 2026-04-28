package it.polimi.ingsw.Network.server;

import it.polimi.ingsw.Network.common.Controller;
import it.polimi.ingsw.Network.common.sessions.SocketSession;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerSocketListener {
    private final ServerSocket serverSocket;
    private final ConnectionManager connectionManager;
    private final Controller controller;

    public ServerSocketListener(ServerSocket serverSocket, ConnectionManager connectionManager, Controller controller) {
        this.serverSocket = serverSocket;
        this.connectionManager = connectionManager;
        this.controller = controller;
    }

    public void start() throws IOException {
        while (!serverSocket.isClosed()) {
            Socket socket = serverSocket.accept();
            SocketSession session = new SocketSession(socket);
            connectionManager.register(session);

            session.onReceiveEvent(event -> {
                synchronized (controller) {
                    event.execute(controller);
                }
            });
            
            session.startListening();
        }
    }
}

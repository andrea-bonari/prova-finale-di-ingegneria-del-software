package it.polimi.ingsw.Network.client;

import it.polimi.ingsw.Network.common.sessions.Session;
import it.polimi.ingsw.Network.common.sessions.SocketSession;

import java.io.IOException;
import java.net.Socket;

public class ConnectionFactory {
    public Session createSession(String host, int port) throws IOException {
        Socket socket = new Socket(host, port);
        SocketSession session = new SocketSession(socket);
        session.startListening();
        return session;
    }
}

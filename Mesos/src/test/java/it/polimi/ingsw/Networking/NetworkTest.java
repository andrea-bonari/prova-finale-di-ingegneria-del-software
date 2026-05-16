package it.polimi.ingsw.Networking;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.Handlers.GameEventBroker;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Network.client.SessionFactory;
import it.polimi.ingsw.Network.server.ConnectionManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

public class NetworkTest {
    private ConnectionManager connectionManager;

    private final String LOCALHOST = "127.0.0.1";
    private final int SOCKET_PORT = 12345;
    private final int RMI_PORT = 1099;

    @BeforeEach
    public void setUp() throws IOException {
        Controller controller = new Controller(new Game(), new GameEventBroker());
        connectionManager = ConnectionManager.create(SOCKET_PORT, RMI_PORT, controller);
    }

    @AfterEach
    public void tearDown() throws Exception {
        try {
            connectionManager.close();
        } catch (Exception _) { }
        connectionManager = null;
    }

    @Test
    public void tryConnectionSocket() throws Exception {
        Session s1 = SessionFactory.createSocketSession(LOCALHOST, SOCKET_PORT, "Andrea", packet -> { });

        Assertions.assertNotNull(s1);
        s1.sendPing();

        Session s2 = SessionFactory.createSocketSession(LOCALHOST, SOCKET_PORT, "Andrea", packet -> { });

        Assertions.assertNull(s2);
    }

    @Test
    public void tryConnectionRMI() throws Exception {
        Session s1 = SessionFactory.createRMISession(LOCALHOST, RMI_PORT, "Andrea", packet -> { });

        Assertions.assertNotNull(s1);
        s1.sendPing();

        Session s2 = SessionFactory.createRMISession(LOCALHOST, RMI_PORT, "Andrea", packet -> { });

        Assertions.assertNull(s2);
    }

    @Test
    public void disconnectionRMI() throws Exception {
        Session s1 = SessionFactory.createRMISession(LOCALHOST, RMI_PORT, "Andrea", packet -> { });
        Assertions.assertNotNull(s1);

        Assertions.assertDoesNotThrow(s1::disconnect);
        Session s2 = SessionFactory.createRMISession(LOCALHOST, RMI_PORT, "Andrea", packet -> { });
        Assertions.assertNotNull(s2);
    }

    @Test
    public void disconnectionSocket() throws Exception {
        Session s1 = SessionFactory.createSocketSession(LOCALHOST, SOCKET_PORT, "Andrea", packet -> { });
        Assertions.assertNotNull(s1);

        Assertions.assertDoesNotThrow(s1::disconnect);
        Session s2 = SessionFactory.createSocketSession(LOCALHOST, SOCKET_PORT, "Andrea", packet -> { });
        Assertions.assertNotNull(s2);
    }

    @Test
    public void invalidUsername() throws Exception {
        Session s1 = SessionFactory.createSocketSession(LOCALHOST, SOCKET_PORT, "", packet -> { });
        Assertions.assertNull(s1);
    }

    @Test
    public void shutdownServer() throws Exception {
        Session s1 = SessionFactory.createSocketSession(LOCALHOST, SOCKET_PORT, "Andrea", packet -> { });
        Assertions.assertNotNull(s1);

        Session s2 = SessionFactory.createRMISession(LOCALHOST, RMI_PORT, "Tommaso", packet -> { });
        //Assertions.assertNotNull(s2);

        connectionManager.close();

        assertEventuallyDisconnected(s1, 1000);
        assertEventuallyDisconnected(s2, 1000);
    }

    private void assertEventuallyDisconnected(Session session, long timeoutMs) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (!session.isConnected()) {
                return;
            }
            Thread.sleep(10);
        }

        Assertions.assertFalse(session.isConnected());
    }
}

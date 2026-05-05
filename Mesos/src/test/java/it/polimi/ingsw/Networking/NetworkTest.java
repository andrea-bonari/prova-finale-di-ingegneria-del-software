package it.polimi.ingsw.Networking;

import it.polimi.ingsw.Network.Controller;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Network.client.SessionFactory;
import it.polimi.ingsw.Network.common.events.Event;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.Network.server.ConnectionManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

public class NetworkTest {
    private ConnectionManager connectionManager;

    private class ControllerStub implements Controller {
    }

    private record PacketStub(String message) implements Packet {
    }

    private final String LOCALHOST = "127.0.0.1";
    private final int SOCKET_PORT = 12345;
    private final int RMI_PORT = 1099;

    private record TestEvent(String message) implements Event {
        @Override
        public void execute(Controller controller, ConnectionManager connectionManager, String senderUsername) {
            connectionManager.sendToPlayer(senderUsername, new PacketStub(message));
        }
    }

    @BeforeEach
    public void setUp() throws IOException {
        connectionManager = new ConnectionManager(SOCKET_PORT, RMI_PORT, new ControllerStub());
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
        Session s1 = SessionFactory.createSocketSession(LOCALHOST, SOCKET_PORT, "Andrea", packet -> {
            assert packet instanceof PacketStub;
            assert ((PacketStub) packet).message.equals("Hello world!");
        });

        Assertions.assertNotNull(s1);
        s1.sendEvent(new TestEvent("Hello world!"));

        Session s2 = SessionFactory.createSocketSession(LOCALHOST, SOCKET_PORT, "Andrea", packet -> { });

        Assertions.assertNull(s2);
    }

    @Test
    public void tryConnectionRMI() throws Exception {
        Session s1 = SessionFactory.createRMISession(LOCALHOST, RMI_PORT, "Andrea", packet -> {
            assert packet instanceof PacketStub;
            assert ((PacketStub) packet).message.equals("Hello world!");
        });

        Assertions.assertNotNull(s1);
        s1.sendEvent(new TestEvent("Hello world!"));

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
        Assertions.assertNotNull(s2);

        connectionManager.close();

        assert !s1.isConnected();
        assert !s2.isConnected();
    }
}

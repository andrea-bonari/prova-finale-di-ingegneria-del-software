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

    private record TestEvent(String message) implements Event {
        @Override
        public void execute(Controller controller, ConnectionManager connectionManager, String senderUsername) {
            connectionManager.sendToPlayer(senderUsername, new PacketStub(message));
        }
    }

    @BeforeEach
    public void setUp() throws IOException {
        connectionManager = new ConnectionManager(12345, 1099, new ControllerStub());
    }

    @AfterEach
    public void tearDown() throws Exception {
        connectionManager.close();
        connectionManager = null;
    }

    @Test
    public void tryHandshakeSocket() throws Exception {
        Session s1 = SessionFactory.createSocketSession("127.0.0.1", 12345, "Andrea", packet -> {
            assert packet instanceof PacketStub;
            assert ((PacketStub) packet).message.equals("Hello world!");
        });

        Assertions.assertNotNull(s1);
        s1.sendEvent(new TestEvent("Hello world!"));

        Session s2 = SessionFactory.createSocketSession("127.0.0.1", 12345, "Andrea", packet -> { });

        Assertions.assertNull(s2);
    }

    @Test
    public void tryHandShakeRMI() throws Exception {
        Session s1 = SessionFactory.createRMISession("127.0.0.1", 1099, "Andrea", packet -> {
            assert packet instanceof PacketStub;
            assert ((PacketStub) packet).message.equals("Hello world!");
        });

        Assertions.assertNotNull(s1);
        s1.sendEvent(new TestEvent("Hello world!"));

        Session s2 = SessionFactory.createRMISession("127.0.0.1", 1099, "Andrea", packet -> { });

        Assertions.assertNull(s2);
    }
}

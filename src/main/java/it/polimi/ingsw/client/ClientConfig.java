package it.polimi.ingsw.client;

/**
 * Configuration class for the client.
 */
public class ClientConfig {
    public final String connectionType;
    public final String host;
    public final int port;
    public final String UI;

    /**
     * Class Constructor
     *
     * @param connectionType Whether the client should connect to the server via RMI or Socket.
     * @param host           The host of the server to connect to.
     * @param port           The port of the server to connect to.
     * @param UI             The type of UI to use for the client (TUI or GUI).
     */
    public ClientConfig(String connectionType, String host, int port, String UI) {
        this.connectionType = connectionType;
        this.host = host;
        this.port = port;
        this.UI = UI;
    }

    @Override
    public String toString() {
        return String.format("Client config {connection=%s, host=%s, port=%d, UI=%s}", connectionType, host, port, UI);
    }
}

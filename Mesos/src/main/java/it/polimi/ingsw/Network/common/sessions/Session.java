package it.polimi.ingsw.Network.common.sessions;

import java.io.Serializable;
import java.util.function.Consumer;

import it.polimi.ingsw.Network.common.packets.Packet;

public interface Session extends AutoCloseable {
    void send(Serializable payload);

    void onReceive(Consumer<Packet> handler);

    void close();

    void setPlayerId(String playerId);

    String getPlayerId();
}

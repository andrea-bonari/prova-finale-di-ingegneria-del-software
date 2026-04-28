package it.polimi.ingsw.Network.server;

import it.polimi.ingsw.Network.common.packets.GamePacket;
import it.polimi.ingsw.Network.common.sessions.SocketSession;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class ConnectionManager {
    private final List<SocketSession> sessions = new CopyOnWriteArrayList<>();
    private final ConcurrentHashMap<String, SocketSession> sessionsByPlayer = new ConcurrentHashMap<>();

    public void register(SocketSession session) {
        sessions.add(session);
        session.setOnClose(() -> unregister(session));
    }

    public void unregister(SocketSession session) {
        sessions.remove(session);
        
        String playerId = session.getPlayerId();
        if (playerId != null) {
            sessionsByPlayer.remove(playerId, session);
        }
    }

    public void bindPlayer(String playerId, SocketSession session) {
        session.setPlayerId(playerId);
        sessions.remove(session);
        sessionsByPlayer.put(playerId, session);
    }

    public void broadcast(Serializable dto) {
        GamePacket packet = new GamePacket(dto);
        for (SocketSession session : sessions) {
            session.send(packet);
        }
    }

    public void sendTo(String playerId, Serializable dto) {
        SocketSession session = sessionsByPlayer.get(playerId);
        if (session != null) {
            session.send(new GamePacket(dto));
        }
    }
}

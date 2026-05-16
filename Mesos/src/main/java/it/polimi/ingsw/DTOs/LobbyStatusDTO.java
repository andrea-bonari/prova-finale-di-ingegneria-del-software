package it.polimi.ingsw.DTOs;

import java.io.Serializable;
import java.util.List;

public record LobbyStatusDTO(
    List<String> playerNames,
    int maxPlayers
) implements Serializable {}

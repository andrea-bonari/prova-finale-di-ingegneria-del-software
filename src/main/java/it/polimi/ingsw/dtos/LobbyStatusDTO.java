package it.polimi.ingsw.dtos;

import java.io.Serializable;
import java.util.List;

/**
 * DTO representing the status of the lobby, including the list of lobbies and their details.
 *
 * @param entries List of {@link LobbyEntryDTO} representing the lobbies and their details.
 */
public record LobbyStatusDTO(List<LobbyEntryDTO> entries) implements Serializable {
    /**
     * DTO representing a single entry in the lobby status, containing the lobby name, list of player names, and maximum number of players.
     *
     * @param lobbyName   The name of the lobby.
     * @param playerNames The list of player names currently in the lobby.
     * @param maxPlayers  The maximum number of players allowed in the lobby.
     */
    public record LobbyEntryDTO(
            String lobbyName,
            List<String> playerNames,
            int maxPlayers
    ) implements Serializable {
    }
}
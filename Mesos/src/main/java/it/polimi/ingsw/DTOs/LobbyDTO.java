package it.polimi.ingsw.DTOs;

import java.io.Serializable;
import java.util.List;

/**
 * Data Transfer Object representing the lobby state.
 * @param players list of lobby players
 * @param minPlayers minimum players required to start
 * @param maxPlayers maximum players allowed
 * @param canStart whether the game can be started
 */
public record LobbyDTO(List<LobbyPlayerDTO> players,
                       int minPlayers,
                       int maxPlayers,
                       boolean canStart) implements Serializable {}

package it.polimi.ingsw.DTOs;

import java.io.Serializable;

/**
 * Data Transfer Object representing a lobby player entry.
 * @param id the player id
 * @param nickname the player nickname
 * @param ready whether the player is ready
 */
public record LobbyPlayerDTO(String id, String nickname, boolean ready) implements Serializable {}

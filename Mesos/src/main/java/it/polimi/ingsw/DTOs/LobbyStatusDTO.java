package it.polimi.ingsw.DTOs;

import java.io.Serializable;
import java.util.List;

public record LobbyStatusDTO(List<LobbyEntryDTO> entries) implements Serializable
{
	public record LobbyEntryDTO(
		String lobbyName,
		List<String> playerNames,
		int maxPlayers
	) implements Serializable {}
}
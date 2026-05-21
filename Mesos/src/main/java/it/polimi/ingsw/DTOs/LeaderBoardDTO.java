package it.polimi.ingsw.DTOs;

import java.io.Serializable;
import java.util.List;

public record LeaderBoardDTO(List<LeaderBoardEntryDTO> entries) implements Serializable
{
	public record LeaderBoardEntryDTO (int position,
										String nickname,
										int prestigePoints,
										int food) implements Serializable {}
}

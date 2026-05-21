package it.polimi.ingsw.DTOs;

import it.polimi.ingsw.Database.Database;

import java.io.Serializable;
import java.util.List;

public record DatabaseDTO(List<DatabaseEntryDTO> entries) implements Serializable {

    public record DatabaseEntryDTO(
            int position,
            String nickname,
            int prestige
    ) implements Serializable {}
}

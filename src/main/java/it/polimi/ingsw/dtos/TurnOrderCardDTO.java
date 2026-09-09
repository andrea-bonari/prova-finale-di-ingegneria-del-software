package it.polimi.ingsw.dtos;

import java.io.Serializable;
import java.util.List;

/**
 * Data Transfer Object representing a snapshot of the {@link it.polimi.ingsw.model.cards.TurnOrderCard}
 *
 * @param slots list of player IDs in slot order; {@code null} entries represent empty (free) slot
 * @param bonus list of food bonus associated with each slot (same size as {@code slots})
 */
public record TurnOrderCardDTO(List<String> slots,
                               List<Integer> bonus) implements Serializable {
}
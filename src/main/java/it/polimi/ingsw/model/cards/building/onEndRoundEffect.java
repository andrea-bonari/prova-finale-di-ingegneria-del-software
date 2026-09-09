package it.polimi.ingsw.model.cards.building;

import it.polimi.ingsw.dtos.DTOMapper;
import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.dtos.OfferCardDTO;
import it.polimi.ingsw.model.cards.OfferCard;
import it.polimi.ingsw.model.Player;

/**
 * Represents a post-round action window phase.
 * Allows the owner a special option to claim an extra card from the offer grid row
 * once standard turn layouts finish processing.
 */
public class onEndRoundEffect implements BuildingEffect {
    private final OfferCard action;

    public onEndRoundEffect(OfferCard action) {
        this.action = action;
    }

    /**
     * Triggers immediate placement of the player's totem identifier marker onto the card tracking grid.
     *
     * @param player the {@link Player} who acquired the building
     */
    @Override
    public void onAcquire(Player player) {
        if (action.getOccupant() != null) {
            action.removeTotem();
        }

        action.placeTotem(player);
    }

    /**
     * Exports a clean DTO structure detailing the valid available bonus purchase parameters
     * for execution during the system cleanup round phases.
     *
     * @return a {@link OfferCardDTO} containing the data for the available end-round action, or {@code null} if no action
     * is provided by this building
     */
    @Override
    public OfferCardDTO onEndRound() {
        return DTOMapper.toDTO(action);
    }

    /**
     *
     */
    @Override
    public String toString() {
        return "After resolving all actions (once all Totems have been moved back to the Turn Order tile) and before the End of the Round phase, you can take 1 Character or 1 Building card (paying its cost) from the top row.";
    }

    @Override
    public String getName() {
        String key = "effect." + getClass().getSimpleName();
        String n = AssetResolver.getName(key);
        return n == null ? getClass().getSimpleName() : n;
    }

    @Override
    public String getDescription() {
        String key = "effect." + getClass().getSimpleName();
        String d = AssetResolver.getDescription(key);
        return d == null ? toString() : d;
    }
}
package it.polimi.ingsw.model.cards.building;

import it.polimi.ingsw.dtos.OfferCardDTO;
import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.event.CavePaintingEventCard;
import it.polimi.ingsw.model.cards.event.HuntEventCard;
import it.polimi.ingsw.model.cards.event.ShamanRitualEventCard;
import it.polimi.ingsw.model.cards.event.SustenanceEventCard;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.utils.AssetResolver;

import java.util.List;

/**
 * Strategy interface defining behavioral extensions for Buildings card.
 */
public interface BuildingEffect {
    /**
     * Callback triggered immediately when the player acquires the card.
     *
     * @param player the {@link Player} who acquired the building
     */
    default void onAcquire(Player player) {
    }

    /**
     * Callback triggered when a Cave Painting event card is resolved.
     *
     * @param card   the active {@link CavePaintingEventCard}
     * @param player the {@link Player}
     */
    default void onEvent(CavePaintingEventCard card, Player player) {
    }

    /**
     * Callback triggered when a Hunt event card is resolved.
     *
     * @param card   the active {@link HuntEventCard}
     * @param player the {@link Player}
     */
    default void onEvent(HuntEventCard card, Player player) {
    }

    /**
     * Callback triggered when a Shaman Ritual event card is resolved.
     *
     * @param card   the active {@link ShamanRitualEventCard}
     * @param player the {@link Player}
     */
    default void onEvent(ShamanRitualEventCard card, Player player) {
    }

    /**
     * Callback triggered when a Sustenance event card is resolved.
     *
     * @param card   the active {@link SustenanceEventCard}
     * @param player the {@link Player}
     */
    default void onEvent(SustenanceEventCard card, Player player) {
    }

    /**
     * Callback triggered when a Character card is added to the player's tribe.
     *
     * @param player the {@link Player} gaining the character card
     * @param card   the {@link CharacterCard} being added
     */
    default void onCharacterAdded(Player player, CharacterCard card) {
    }

    /**
     * Callback triggered at the end of the game. Typically, handles calculation for final prestige point awards.
     *
     * @param player the {@link Player} whose endgame score is being calculated
     */
    default void onEndGame(Player player) {
    }

    /**
     * Callback triggered at the end of the round, offering special action card capability.
     *
     * @return a {@link OfferCardDTO} containing the data for the available end-round action, or {@code null} if no action
     * is provided by this building
     */
    default OfferCardDTO onEndRound() {
        return null;
    }

    /**
     * Callback triggered at the conclusion of a player's individual turn.
     *
     * @param player       the {@link Player} concluding his turn
     * @param hasFoodBonus {@code true} if the player meets the requirements for food bonus
     */
    default void onEndTurn(Player player, boolean hasFoodBonus) {
    }

    /**
     * Provides the texture paths for the building effect, typically used for rendering the card's visual representation in the game interface.
     *
     * @return a list of strings representing the file paths to the textures associated with this building effect
     */
    default List<String> getTexturePaths() {
        String key = "effect." + getClass().getSimpleName();
        List<String> fromCatalog = AssetResolver.getTextures(key);
        if (!fromCatalog.isEmpty()) return fromCatalog;

        return List.of(String.format("proprietary/cards_details/building_%s.png", getClass().getSimpleName().toLowerCase()));
    }

    /**
     * Name to display for this building effect.
     */
    default String getName() {
        String key = "effect." + getClass().getSimpleName();
        String n = AssetResolver.getName(key);
        return n == null ? getClass().getSimpleName() : n;
    }

    /**
     * Description text for this building effect.
     */
    default String getDescription() {
        String key = "effect." + getClass().getSimpleName();
        String d = AssetResolver.getDescription(key);
        return d == null ? this.toString() : d;
    }
}
package it.polimi.ingsw.model;

import it.polimi.ingsw.model.cards.BuildingCard;
import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.TribeCard;
import it.polimi.ingsw.model.cards.visitors.character.ArtistCollector;
import it.polimi.ingsw.model.cards.visitors.character.CharacterTypeCollector;
import it.polimi.ingsw.model.cards.visitors.character.InventorCollector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents the player's tribe during the game.<p>
 * Provides utility methods to query and manage cards, filtering, and calculating game-related values.
 */
public class Tribe {
    private final List<TribeCard> cards;

    /**
     * Constructs a new Tribe instance with an empty list of cards.
     */
    public Tribe() {
        this.cards = new ArrayList<TribeCard>();
    }

    //general methods

    /**
     * Adds a card to the tribe's collection.
     *
     * @param card the {@link TribeCard} to be added
     */
    public void addCard(TribeCard card) {
        cards.add(card);
    }

    /**
     * Removes a card from the tribe's collection.
     *
     * @return true if the card was successfully removed, false if the card was not found
     */
    public List<TribeCard> getCards() {
        return Collections.unmodifiableList(cards);
    }

    /**
     * Return all character cards it the tribe.
     *
     * @return unmodifiable list of {@link CharacterCard}
     */
    public List<CharacterCard> getCharacters() {
        return cards.stream()
                .flatMap(c -> c.asCharacter().stream())
                .toList();
    }

    /**
     * Return all building cards it the tribe.
     *
     * @return unmodifiable list of {@link BuildingCard}
     */
    public List<BuildingCard> getBuildings() {
        return cards.stream()
                .flatMap(c -> c.asBuilding().stream())
                .toList();
    }

    /**
     * Count all {@link CharacterCard} of a given type.
     *
     * @param type supplier of a {@link CharacterTypeCollector}
     * @return number of character cards of the specified type
     */
    public int countCharacterType(CharacterTypeCollector type) {
        return getCharacterType(type).size();
    }

    /**
     * Return all character of a given type.
     *
     * @param collector the {@link CharacterTypeCollector} to collect all objects of the same type
     * @return list of {@link CharacterCard} of the specified type
     */
    public List<CharacterCard> getCharacterType(CharacterTypeCollector collector) {
        getCharacters().forEach(c -> c.accept(collector));
        return collector.getCollected();
    }

    /**
     * Calculates the total builder discount provided by the all cards in the tribe.
     *
     * @return total builder discount value
     */
    public int getBuilderDiscount() {
        return cards.stream()
                .mapToInt(TribeCard::getBuilderDiscount)
                .sum();
    }

    /**
     * Calculates the total number of ritual icons in the tribe.
     *
     * @return total ritual icon count
     */
    public int getTotalShamanIcons() {
        return cards.stream()
                .mapToInt(TribeCard::getRitualIcons)
                .sum();
    }

    /**
     * Calculate the total score of the tribe<p>
     * The score isc computed as:
     * <ul>
     *     <li>Inventor score base on distinct invention icons</li>
     *     <li>10 points every 2 artist</li>
     *     <li>Sum of every prestige points from all cards</li>
     * </ul>
     *
     * @return the total score of the tribe
     */
    public int calculateScore() {
        return calculateInventorsScore()
                + (countCharacterType(new ArtistCollector()) / 2) * 10
                + cards.stream()
                .mapToInt(TribeCard::getPrestigePoint).sum();
    }

    /**
     * Calculate the score contribution of inventor characters.<p>
     * The score is equal to:
     * <pre>
     *     number_of_inventors * number_of_distinct_invention_icons
     * </pre>
     *
     * @return inventor score
     */
    private int calculateInventorsScore() {
        List<CharacterCard> inventors = getCharacterType(new InventorCollector());

        int distinctIcons = (int) inventors.stream()
                .map(CharacterCard::getInventionIcon)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        return inventors.size() * distinctIcons;
    }

    /**
     * Copy constructor
     *
     * @param source the tribe to copy
     */
    public Tribe(Tribe source) {
        this.cards = new ArrayList<>(source.getCards());
    }
}
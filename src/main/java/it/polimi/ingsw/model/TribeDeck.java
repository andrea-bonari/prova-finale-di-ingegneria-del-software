package it.polimi.ingsw.model;

import it.polimi.ingsw.model.cards.BuildingCard;
import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.EventCard;

import java.util.*;

/**
 * Represent the maid deck of the game.<p>
 * The {@link TribeDeck} contains all playable cards divided into:
 * <ul>
 *     <li>{@link CharacterCard} and {@link EventCard}</li>
 *     <li>{@link BuildingCard}</li>
 * </ul><p>
 * The deck is initialized based on the number of the players:
 * <ul>
 *     <li>Character cards are filtered by supported player count</li>
 *     <li>Cards are grouped by era</li>
 *     <li>Each era is shuffled independently</li>
 * </ul><p>
 * Building cards are not part of the main draw pile, but are stored separately.
 */
public class TribeDeck {
    private final Deque<Card> cards;
    private final Map<Integer, List<Card>> buildings;

    /**
     * Construct and initialized the deck based on provided cards and number of players
     *
     * @param allCards      the complete list of available cards
     * @param playersNumber the number of the player in the game
     */
    public TribeDeck(List<Card> allCards, int playersNumber) {
        this.cards = new ArrayDeque<>();
        this.buildings = new HashMap<>();

        List<Card> characters = new ArrayList<>(allCards.stream().filter(c -> !c.isBuilding() && !c.isEvent() && ((CharacterCard) c).getPlayersNumber() <= playersNumber).toList());
        List<Card> buildings = new ArrayList<>(allCards.stream().filter(Card::isBuilding).toList());
        List<Card> events = new ArrayList<>(allCards.stream().filter(Card::isEvent).toList());
        List<Card> finalEvents = new ArrayList<>(events.stream().filter(c -> ((EventCard) c).isFinal()).toList());

        List<Card> era1 = new ArrayList<>(characters.stream().filter(c -> c.getEra() == 1).toList());
        List<Card> era2 = new ArrayList<>(characters.stream().filter(c -> c.getEra() == 2).toList());
        List<Card> era3 = new ArrayList<>(characters.stream().filter(c -> c.getEra() == 3).toList());

        era1.addAll(events.stream().filter(c -> c.getEra() == 1).toList());
        era2.addAll(events.stream().filter(c -> c.getEra() == 2).toList());
        era3.addAll(events.stream().filter(c -> c.getEra() == 3 && !((EventCard) c).isFinal()).toList());

        Collections.shuffle(buildings);

        int b1 = 0, b2 = 0, b3 = 0;

        switch (playersNumber) {
            case 2 -> {
                b1 = 1;
                b2 = 2;
                b3 = 3;
            }
            case 3 -> {
                b1 = 2;
                b2 = 2;
                b3 = 4;
            }
            case 4 -> {
                b1 = 2;
                b2 = 3;
                b3 = 4;
            }
            case 5 -> {
                b1 = 2;
                b2 = 3;
                b3 = 5;
            }
        }

        List<Card> era1Building = buildings.stream().filter(c -> c.getEra() == 1).toList();
        List<Card> era2Building = buildings.stream().filter(c -> c.getEra() == 2).toList();
        List<Card> era3Building = buildings.stream().filter(c -> c.getEra() == 3).toList();

        this.buildings.put(1, era1Building.subList(0, Math.min(era1Building.size(), b1)));
        this.buildings.put(2, era2Building.subList(0, Math.min(era2Building.size(), b2)));
        this.buildings.put(3, era3Building.subList(0, Math.min(era3Building.size(), b3)));

        Collections.shuffle(era1);
        Collections.shuffle(era2);
        Collections.shuffle(era3);
        Collections.shuffle(finalEvents);

        this.cards.addAll(era1);
        this.cards.addAll(era2);
        this.cards.addAll(era3);
        this.cards.addAll(finalEvents);
    }

    /**
     * Draws the top card from the deck.
     *
     * @return the next {@link Card} in the deck, typically a {@link CharacterCard} or {@link EventCard},
     * {@code null} if the deck is empty
     */
    public Card draw() {
        return cards.pollFirst();
    }

    /**
     * Returns the list of {@link BuildingCard} for a given era.
     *
     * @param era the era (1, 2, 3)
     * @return an unmodifiable list of buildings for the specified era, {@code null} if the era doesn't exist
     */
    public List<Card> drawBuildings(int era) {
        return buildings.get(era);
    }

    /**
     * Check whether the deck is empty.
     *
     * @return {@code true} if there are no more cards to draw, {@code false} otherwise
     */
    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * Retrieves the era of the card on the top of the deck;
     *
     * @return the current era value
     */
    public int currentEra() {
        try {
            return cards.getFirst().getEra();
        } catch (NoSuchElementException e) {
            return 3;
        }
    }
}
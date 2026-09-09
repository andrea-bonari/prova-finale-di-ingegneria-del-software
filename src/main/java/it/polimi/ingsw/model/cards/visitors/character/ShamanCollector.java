package it.polimi.ingsw.model.cards.visitors.character;

import it.polimi.ingsw.model.cards.character.ShamanCard;

/**
 * Collector visitor that gathers all visited {@link ShamanCard}s.
 */
public class ShamanCollector extends CharacterTypeCollector {

    /**
     * Visits a {@link ShamanCard} and adds it to the collection of collected cards.
     *
     * @param c the {@link ShamanCard} to be visited and collected
     */
    @Override
    public void visit(ShamanCard c) {
        collected.add(c);
    }

    /**
     * @return a string representation of the visitor, indicating that it collects Shaman cards.
     */
    @Override
    public String toString() {
        return "Shaman";
    }
}
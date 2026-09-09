package it.polimi.ingsw.model.cards.visitors.character;

import it.polimi.ingsw.model.cards.character.HunterCard;

/**
 * Collector visitor that gathers all visited {@link HunterCard}s.
 */
public class HunterCollector extends CharacterTypeCollector {

    /**
     * Visits a {@link HunterCard} and adds it to the collection of collected cards.
     *
     * @param c the {@link HunterCard} to be visited and collected
     */
    @Override
    public void visit(HunterCard c) {
        collected.add(c);
    }

    /**
     * @return a string representation of the visitor, indicating that it collects Hunter cards.
     */
    @Override
    public String toString() {
        return "Hunter";
    }
}
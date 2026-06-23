package it.polimi.ingsw.Model.Cards.Visitors.Character;

import it.polimi.ingsw.Model.Cards.Character.GathererCard;

/**
 * Collector visitor that gathers all visited {@link GathererCard}s.
 */
public class GathererCollector extends CharacterTypeCollector {

    /**
     * Visits a {@link GathererCard} and adds it to the collection of collected cards.
     * @param c the {@link GathererCard} to be visited and collected
     */
    @Override public void visit(GathererCard c) {
        collected.add(c);
    }

    /**
     * @return a string representation of the visitor, indicating that it collects Gatherer cards.
     */
    @Override
    public String toString() {
        return "Gatherer";
    }
}
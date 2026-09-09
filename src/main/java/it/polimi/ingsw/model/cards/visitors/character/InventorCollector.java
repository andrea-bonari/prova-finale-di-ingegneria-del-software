package it.polimi.ingsw.model.cards.visitors.character;

import it.polimi.ingsw.model.cards.character.InventorCard;

/**
 * Collector visitor that gathers all visited {@link InventorCard}s.
 */
public class InventorCollector extends CharacterTypeCollector {

    /**
     * Visits an {@link InventorCard} and adds it to the collection of collected cards.
     *
     * @param c the {@link InventorCard} to be visited and collected
     */
    @Override
    public void visit(InventorCard c) {
        collected.add(c);
    }

    /**
     * @return a string representation of the visitor, indicating that it collects Inventor cards.
     */
    @Override
    public String toString() {
        return "Inventor";
    }
}
package it.polimi.ingsw.model.cards.visitors.character;

import it.polimi.ingsw.model.cards.character.BuilderCard;

/**
 * Collector visitor that gathers all visited {@link BuilderCard}s.
 */
public class BuilderCollector extends CharacterTypeCollector {

    /**
     * Visits a {@link BuilderCard} and adds it to the collection of collected cards.
     *
     * @param c the {@link BuilderCard} to be visited and collected
     */
    @Override
    public void visit(BuilderCard c) {
        collected.add(c);
    }

    /**
     * @return a string representation of the visitor, indicating that it collects Builder cards.
     */
    @Override
    public String toString() {
        return "Builder";
    }
}
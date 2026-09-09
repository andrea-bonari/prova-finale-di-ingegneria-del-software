package it.polimi.ingsw.model.cards.visitors.character;

import it.polimi.ingsw.model.cards.character.ArtistCard;

/**
 * Collector visitor that gathers all visited {@link ArtistCard}s.
 */
public class ArtistCollector extends CharacterTypeCollector {

    /**
     * Visits an {@link ArtistCard} and adds it to the collection of collected cards.
     *
     * @param c the {@link ArtistCard} to be visited and collected
     */
    @Override
    public void visit(ArtistCard c) {
        collected.add(c);
    }

    /**
     * @return a string representation of the visitor, indicating that it collects Artist cards.
     */
    @Override
    public String toString() {
        return "Artist";
    }
}
package it.polimi.ingsw.Model.Cards.Visitors.Character;

import it.polimi.ingsw.Model.Cards.Character.ArtistCard;

/**
 * Collector visitor that gathers all visited {@link ArtistCard}s.
 */
public class ArtistCollector extends CharacterTypeCollector {

    @Override public void visit(ArtistCard c) {
        collected.add(c);
    }

    @Override
    public String toString() {
        return "Artist";
    }
}
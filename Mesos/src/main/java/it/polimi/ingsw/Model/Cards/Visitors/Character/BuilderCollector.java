package it.polimi.ingsw.Model.Cards.Visitors.Character;

import it.polimi.ingsw.Model.Cards.Character.BuilderCard;

/**
 * Collector visitor that gathers all visited {@link BuilderCard}s.
 */
public class BuilderCollector extends CharacterTypeCollector {

    @Override public void visit(BuilderCard c) {
        collected.add(c);
    }

    @Override
    public String toString() {
        return "Builder";
    }
}
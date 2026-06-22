package it.polimi.ingsw.Model.Cards.Visitors.Character;

import it.polimi.ingsw.Model.Cards.Character.HunterCard;

/**
 * Collector visitor that gathers all visited {@link HunterCard}s.
 */
public class HunterCollector extends CharacterTypeCollector {

    @Override public void visit(HunterCard c) {
        collected.add(c);
    }

    @Override
    public String toString() {
        return "Hunter";
    }
}
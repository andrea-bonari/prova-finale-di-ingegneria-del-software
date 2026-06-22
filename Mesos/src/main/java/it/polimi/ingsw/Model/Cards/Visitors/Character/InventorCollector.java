package it.polimi.ingsw.Model.Cards.Visitors.Character;

import it.polimi.ingsw.Model.Cards.Character.InventorCard;

/**
 * Collector visitor that gathers all visited {@link InventorCard}s.
 */
public class InventorCollector extends CharacterTypeCollector {

	@Override public void visit(InventorCard c) { collected.add(c); }

    @Override
    public String toString() {
        return "Inventor";
    }
}
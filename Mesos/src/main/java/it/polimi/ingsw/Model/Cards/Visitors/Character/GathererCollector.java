package it.polimi.ingsw.Model.Cards.Visitors.Character;

import it.polimi.ingsw.Model.Cards.Character.GathererCard;

public class GathererCollector extends CharacterTypeCollector {

    @Override public void visit(GathererCard c) {
        collected.add(c);
    }

    @Override
    public String toString() {
        return "Gatherer";
    }

}

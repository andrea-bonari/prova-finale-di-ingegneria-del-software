package it.polimi.ingsw.Model.Cards.Visitors.Character;

import it.polimi.ingsw.Model.Cards.Character.ShamanCard;

public class ShamanCollector extends CharacterTypeCollector {

    @Override public void visit(ShamanCard c) {
        collected.add(c);
    }


    @Override
    public String toString() {
        return "Shaman";
    }
}

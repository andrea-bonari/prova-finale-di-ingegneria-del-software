package it.polimi.ingsw.Model.Cards.Visitors.Character;

import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Model.Cards.Character.*;

import java.util.ArrayList;
import java.util.List;

public abstract class CharacterTypeCollector implements CharacterCardVisitor {
        protected final List<CharacterCard> collected = new ArrayList<>();

        public List<CharacterCard> getCollected() { return collected; }


        @Override public void visit(HunterCard c)     {}
        @Override public void visit(ShamanCard c)     {}
        @Override public void visit(ArtistCard c)     {}
        @Override public void visit(BuilderCard c)   {}
        @Override public void visit(InventorCard c) {}
        @Override public void visit(GathererCard c) {}
    }

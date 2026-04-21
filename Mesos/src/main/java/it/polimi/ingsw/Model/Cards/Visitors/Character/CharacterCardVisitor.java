package it.polimi.ingsw.Model.Cards.Visitors.Character;

import it.polimi.ingsw.Model.Cards.Character.*;


/**
 * Visitor pattern Interface to inspect Character cards
 */
public interface CharacterCardVisitor {
    void visit(ArtistCard card);
    void visit(BuilderCard card);
    void visit(GathererCard card);
    void visit(HunterCard card);
    void visit(InventorCard card);
    void visit(ShamanCard card);
}

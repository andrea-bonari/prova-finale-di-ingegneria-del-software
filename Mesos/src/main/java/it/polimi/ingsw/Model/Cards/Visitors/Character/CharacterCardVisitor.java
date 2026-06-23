package it.polimi.ingsw.Model.Cards.Visitors.Character;

import it.polimi.ingsw.Model.Cards.Character.*;

/**
 * Visitor pattern Interface to inspect Character cards
 */
public interface CharacterCardVisitor {
    /**
     * Visits a specific type of character card and performs an operation defined by the visitor implementation.
     * @param card the character card to be visited
     */
    void visit(ArtistCard card);

    /**
     * Visits a specific type of character card and performs an operation defined by the visitor implementation.
     * @param card the character card to be visited
     */
    void visit(BuilderCard card);

    /**
     * Visits a specific type of character card and performs an operation defined by the visitor implementation.
     * @param card the character card to be visited
     */
    void visit(GathererCard card);

    /**
     * Visits a specific type of character card and performs an operation defined by the visitor implementation.
     * @param card the character card to be visited
     */
    void visit(HunterCard card);

    /**
     * Visits a specific type of character card and performs an operation defined by the visitor implementation.
     * @param card the character card to be visited
     */
    void visit(InventorCard card);

    /**
     * Visits a specific type of character card and performs an operation defined by the visitor implementation.
     * @param card the character card to be visited
     */
    void visit(ShamanCard card);
}
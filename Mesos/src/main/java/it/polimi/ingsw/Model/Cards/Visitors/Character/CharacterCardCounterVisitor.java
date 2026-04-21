package it.polimi.ingsw.Model.Cards.Visitors.Character;

import it.polimi.ingsw.Model.Cards.Character.*;
import it.polimi.ingsw.Model.Cards.CharacterCard;

public class CharacterCardCounterVisitor implements CharacterCardVisitor {

    public CharacterCardCounterVisitor() {}

    int artistNumber = 0;
    int builderNumber = 0;
    int gathererNumber = 0;
    int hunterNumber = 0;
    int inventorNumber = 0;
    int shamanNumber = 0;

    public void visit(CharacterCard card) {
        return;
    }

    @Override
    public void visit(ArtistCard card) {
        artistNumber++;
    }


    @Override
    public void visit(BuilderCard card) {
        builderNumber++;
    }


    @Override
    public void visit(GathererCard card) {
        gathererNumber++;
    }

    @Override
    public void visit(HunterCard card) {
        hunterNumber++;
    }


    @Override
    public void visit(InventorCard card) {
        inventorNumber ++;
    }


    @Override
    public void visit(ShamanCard card) {
        shamanNumber ++;
    }

    public int getArtistNumber() {
        return artistNumber;
    }

    public int getBuilderNumber() {
        return builderNumber;
    }

    public int getGathererNumber() {
        return gathererNumber;
    }

    public int getHunterNumber() {
        return hunterNumber;
    }

    public int getInventorNumber() {
        return inventorNumber;
    }

    public int getShamanNumber() {
        return shamanNumber;
    }
}

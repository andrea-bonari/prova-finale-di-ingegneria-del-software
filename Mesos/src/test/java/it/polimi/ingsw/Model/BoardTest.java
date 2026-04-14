package it.polimi.ingsw.Model;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.polimi.ingsw.Model.Cards.BuildingCard;
import it.polimi.ingsw.Model.Cards.Card;

public class BoardTest {
    private Board board;

    @BeforeAll
    static void initAll() {
        System.out.println("Starting BoardTest...");
    }

    @BeforeEach
    void setUp() {
        board = new Board();

        board.addToUpperRow(new Card(1, "Mock Upper Card 1") {});
        board.addToUpperRow(new Card(1, "Mock Upper Card 2") {});
        board.addToUpperRow(new BuildingCard(0, "Mock Upper Building Card 1", 2, 2, null));
        board.addToLowerRow(new Card(1, "Mock Lower Card 1") {});
        board.addToLowerRow(new Card(1, "Mock Lower Card 2") {});
    }

    @AfterEach
    void tearDown() {
        board = null;
    }

    @AfterAll
    static void tearDownAll() {
        System.out.println("BoardTest completed.");
    }

    @Test
    void testBoardRemove() {
        Card removedUpperCard = board.removeFromUpperRow(1);
        assert removedUpperCard.getId().equals("Mock Upper Card 2");
        assert board.getUpperRow().size() == 2;
        assert board.getUpperRow().stream().noneMatch(c -> c.getId().equals("Mock Upper Card 2"));

        Card removedLowerCard = board.removeFromLowerRow(0);
        assert removedLowerCard.getId().equals("Mock Lower Card 1");
        assert board.getLowerRow().size() == 1;
        assert board.getLowerRow().stream().noneMatch(c -> c.getId().equals("Mock Lower Card 1"));

        Card newCard = new Card(1, "New Mock Card") {};
        board.addToUpperRow(newCard);
        assert board.getUpperRow().size() == 3;
        assert board.getUpperRow().stream().anyMatch(c -> c.getId().equals("New Mock Card"));

        board.removeFromUpperRow(newCard);
        assert board.getUpperRow().size() == 2;
        assert board.getUpperRow().stream().noneMatch(c -> c.getId().equals("New Mock Card"));
    }

    @Test
    void testBoardRemoveException() {
        assertThrows(IndexOutOfBoundsException.class, () -> board.removeFromUpperRow(5));
        assertThrows(IndexOutOfBoundsException.class, () -> board.removeFromLowerRow(5));
    }

    @Test
    void testMoveToLower() {
        board.moveToLowerRow();
        // size must be 1 and only have the building card in upper row
        // lower row must have the two upper cards and the two lower cards
        assert board.getUpperRow().size() == 1;
        assert board.getUpperRow().stream().allMatch(Card::isBuilding);
        assert board.getLowerRow().size() == 4;
        assert board.getLowerRow().stream().anyMatch(c -> c.getId().equals("Mock Upper Card 1"));
        assert board.getLowerRow().stream().anyMatch(c -> c.getId().equals("Mock Upper Card 2"));
        assert board.getLowerRow().stream().anyMatch(c -> c.getId().equals("Mock Lower Card 1"));
        assert board.getLowerRow().stream().anyMatch(c -> c.getId().equals("Mock Lower Card 2"));
    }

    @Test
    void testDiscardLowerBuildings() {
        board.addToLowerRow(new BuildingCard(0, "Mock building card", 0, 0, null));
        
        board.discardLowerBuildings();
        assert board.getLowerRow().stream().noneMatch(Card::isBuilding);
    }

    @Test
    void testDiscardLowerRowNoBuildings() {
        board.addToLowerRow(new BuildingCard(0, "Mock building card", 0, 0, null));
        board.discardLowerRowNoBuildings();
        assert board.getLowerRow().stream().allMatch(Card::isBuilding);
    }
}

package it.polimi.ingsw.model;

import static org.junit.jupiter.api.Assertions.assertThrows;

import it.polimi.ingsw.model.cards.building.onendgameeffect.Add25Points;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.model.cards.BuildingCard;
import it.polimi.ingsw.model.cards.Card;

public class BoardTest {
    private Board board;

    /**
     * Test Initialization
     */
    @BeforeAll
    static void initAll() {
        System.out.println("Starting BoardTest...");
    }

    /**
     * Test setup
     */
    @BeforeEach
    void setUp() {
        board = new Board();

        board.addToUpperRow(new Card(1, "Mock Upper Card 1") {
        });
        board.addToUpperRow(new Card(1, "Mock Upper Card 2") {
        });
        board.addToUpperRow(new BuildingCard(0, "Mock Upper Building Card 1", 2, 2, new Add25Points()));
        board.addToLowerRow(new Card(1, "Mock Lower Card 1") {
        });
        board.addToLowerRow(new Card(1, "Mock Lower Card 2") {
        });
    }


    /**
     * Test cleanup
     */
    @AfterEach
    void tearDown() {
        board = null;
    }

    /**
     * Final message
     */
    @AfterAll
    static void tearDownAll() {
        System.out.println("BoardTest completed.");
    }

    /**
     * Test removing cards from the board
     */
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

        Card newCard = new Card(1, "New Mock Card") {
        };
        board.addToUpperRow(newCard);
        assert board.getUpperRow().size() == 3;
        assert board.getUpperRow().stream().anyMatch(c -> c.getId().equals("New Mock Card"));

        board.removeFromUpperRow(newCard);
        assert board.getUpperRow().size() == 2;
        assert board.getUpperRow().stream().noneMatch(c -> c.getId().equals("New Mock Card"));
    }

    /**
     * Tests that an exception is thrown if an invalid card is removed
     */
    @Test
    void testBoardRemoveException() {
        assertThrows(IndexOutOfBoundsException.class, () -> board.removeFromUpperRow(5));
        assertThrows(IndexOutOfBoundsException.class, () -> board.removeFromLowerRow(5));
    }

    /**
     * Tests moving cards to the lower row
     */
    @Test
    void testMoveToLower() {
        board.moveToLowerRow();

        assert board.getUpperRow().size() == 1;
        assert board.getUpperRow().stream().allMatch(Card::isBuilding);
        assert board.getLowerRow().size() == 4;
        assert board.getLowerRow().stream().anyMatch(c -> c.getId().equals("Mock Upper Card 1"));
        assert board.getLowerRow().stream().anyMatch(c -> c.getId().equals("Mock Upper Card 2"));
        assert board.getLowerRow().stream().anyMatch(c -> c.getId().equals("Mock Lower Card 1"));
        assert board.getLowerRow().stream().anyMatch(c -> c.getId().equals("Mock Lower Card 2"));
    }

    /**
     * Tests discarding lower row with buildings
     */
    @Test
    void testDiscardLowerBuildings() {
        board.addToLowerRow(new BuildingCard(0, "Mock building card", 0, 0, null));

        board.discardLowerBuildings();
        assert board.getLowerRow().stream().noneMatch(Card::isBuilding);
    }


    /**
     * Tests discarding the lower row without buildings
     */
    @Test
    void testDiscardLowerRowNoBuildings() {
        board.addToLowerRow(new BuildingCard(0, "Mock building card", 0, 0, new Add25Points()));
        board.discardLowerRowNoBuildings();
        assert board.getLowerRow().stream().allMatch(Card::isBuilding);
    }
}

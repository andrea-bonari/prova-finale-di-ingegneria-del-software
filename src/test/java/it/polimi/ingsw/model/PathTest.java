package it.polimi.ingsw.model;

import it.polimi.ingsw.model.cards.OfferCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PathTest {
    private Path path;
    private OfferCard card1 = new OfferCard('C', 2, 0, 1, 0);
    private OfferCard card2 = new OfferCard('B', 2, 1, 0, 0);
    private OfferCard card3 = new OfferCard('D', 2, 0, 1, 2);
    Player player1 = new Player("123", "p1");
    Player player2 = new Player("132", "p2");

    /**
     * Setup before test
     */
    @BeforeEach
    void setup() {
        List<OfferCard> p = new ArrayList<>(List.of(card1, card2, card3));
        path = new Path(p, 3);
    }

    /**
     * Test if path is ordered upon building
     */
    @Test
    void isOrderedWhenBuiltTest() {
        List<OfferCard> res = path.getPath();

        assertEquals(3, res.size());
        assertEquals(card1, res.get(1));
        assertEquals(card2, res.get(0));
        assertEquals(card3, res.get(2));
    }


    /**
     * Test getting order without an occupant
     */
    @Test
    void getOrderWithNoOccupant() {
        assertEquals(0, path.getTurnOrder().size());
    }

    /**
     * Test if calling get returns an ordered result
     */
    @Test
    void testIfGetOrderIsInOrder() {
        path.placeTotem(player1, 'B');
        path.placeTotem(player2, 'C');

        List<Player> res = path.getTurnOrder();

        assertEquals(player1, res.get(0));
        assertEquals(player2, res.get(1));
    }


    /**
     * Test place totem fail
     */
    @Test
    void placeTotemFailTest() {
        assertThrows(IndexOutOfBoundsException.class, () -> path.placeTotem(player1, 'F'));
    }


    /**
     * Tests placing a totem in an occupied card
     */
    @Test
    void placeTotemOnOccupiedCardTest() {
        path.placeTotem(player2, 'B');
        assertThrows(IllegalStateException.class, () -> path.placeTotem(player1, 'B'));
    }

    /**
     * Test getting the first occupant of the path order card
     */
    @Test
    void getFirstOccupantTest() {
        path.placeTotem(player1, 'B');
        assertEquals(player1, path.getFirstOccupiedCard().getOccupant());
    }

    /**
     * Tests removing a totem
     */
    @Test
    void removeTotemTest() {
        path.placeTotem(player1, 'B');
        path.removeTotem(player1);

        assertEquals(0, path.getTurnOrder().size());
    }


    /**
     * Test removing a totem that hasn't been placed
     */
    @Test
    void removeUnplacedTotem() {
        path.placeTotem(player1, 'B');
        path.removeTotem(player2);
        assertEquals(1, path.getTurnOrder().size());
    }

    /**
     * Test building a path with an invalid number of players
     */
    @Test
    void buildPathTest() {
        List<OfferCard> p = new ArrayList<>(List.of(card1, card2, card3));
        assertThrows(IllegalArgumentException.class, () -> new Path(p, -1));
    }
}

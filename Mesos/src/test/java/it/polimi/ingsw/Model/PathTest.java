package it.polimi.ingsw.Model;

import it.polimi.ingsw.Model.Cards.OfferCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PathTest
{
	private Path path;
	private OfferCard card1=new OfferCard('C', 2, 0, 1, 0);
	private OfferCard card2=new OfferCard('B', 2, 1, 0, 0);
	private OfferCard card3=new OfferCard('D', 2, 0, 1, 2);
	Player player1=new Player("123", "p1");
	Player player2=new Player("132", "p2");

	@BeforeEach
	void setup()
	{
		List<OfferCard> p=new ArrayList<>(List.of(card1, card2, card3));
		path=new Path(p, 3);
	}

	@Test
	void isOrderedWhenBuiltTest()
	{
		List<OfferCard> res=path.getPath();

		assertEquals(3, res.size());
		assertEquals(card1, res.get(1));
		assertEquals(card2, res.get(0));
		assertEquals(card3, res.get(2));
	}

	@Test
	void getOrderWithNoOccupant()
	{
		assertEquals(0, path.getTurnOrder().size());
	}

	@Test
	void testIfGetOrderIsInOrder()
	{
		path.placeTotem(player1, 'B');
		path.placeTotem(player2, 'C');

		List<Player> res=path.getTurnOrder();

		assertEquals(player1, res.get(0));
		assertEquals(player2, res.get(1));
	}

	@Test
	void placeTotemFailTest()
	{
		assertThrows(IndexOutOfBoundsException.class, () -> path.placeTotem(player1, 'F'));
	}

	@Test
	void placeTotemOnOccupiedCardTest()
	{
		path.placeTotem(player2, 'B');
		assertThrows(IllegalStateException.class, () -> path.placeTotem(player1, 'B'));
	}

	@Test
	void getFirstOccupantTest()
	{
		path.placeTotem(player1, 'B');
		assertEquals(player1, path.getFirstOccupiedCard().getOccupant());
	}

	@Test
	void removeTotemTest()
	{
		path.placeTotem(player1, 'B');
		path.removeTotem(player1);

		assertEquals(0, path.getTurnOrder().size());
	}

	@Test
	void removeUnplacedTotem()
	{
		path.placeTotem(player1, 'B');
		path.removeTotem(player2);
		assertEquals(1, path.getTurnOrder().size());
	}

	@Test
	void buildPathTest()
	{
		List<OfferCard> p=new ArrayList<>(List.of(card1, card2, card3));
		assertThrows(IllegalArgumentException.class, () -> new Path(p, -1));
	}
}

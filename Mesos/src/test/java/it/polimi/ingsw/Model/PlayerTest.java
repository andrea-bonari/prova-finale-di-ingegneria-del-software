package it.polimi.ingsw.Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static junit.framework.Assert.assertEquals;

public class PlayerTest
{
	private Player player=new Player("123", "nick");

	@BeforeEach
	void setup()
	{
		player.setFood(100);
		player.setPrestigePoint(100);
	}

	@Test
	void spendFoodTest()
	{
		player.spendFood(10);
		assertEquals(90, player.getFood());
	}
}

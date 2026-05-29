package it.polimi.ingsw.Model;

import it.polimi.ingsw.Exceptions.NotEnoughFoodException;
import it.polimi.ingsw.Model.Cards.Building.OnAddingCardEffect.SixDifferentCharacterSetFoodEffect;
import it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect.Add25Points;
import it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect.AddPPType;
import it.polimi.ingsw.Model.Cards.BuildingCard;
import it.polimi.ingsw.Model.Cards.Character.BuilderCard;
import it.polimi.ingsw.Model.Cards.Character.HunterCard;
import it.polimi.ingsw.Model.Cards.Character.ShamanCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.BuilderCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static junit.framework.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

	@Test
	void getBuildingTest()
	{
		player.addToTribe(new BuildingCard(1, "1", 1, 0, new Add25Points()));
		player.addToTribe(new BuildingCard(1, "2", 3, 1, new AddPPType(1, new BuilderCollector())));
		player.addToTribe(new BuilderCard(1, "3", 2, 1, 2));

		assertEquals(2, player.getBuildings().size());
	}

	@Test
	void calculateFinalScoreTest()
	{
		player.addToTribe(new BuildingCard(1, "1", 1, 1, new Add25Points()));
		player.addToTribe(new BuildingCard(1, "2", 3, 1, new AddPPType(1, new BuilderCollector())));
		player.addToTribe(new BuilderCard(1, "3", 2, 1, 2));

		player.calculateFinalScore();
		assertEquals(130, player.getPrestigePoint());
	}

	@Test
	void addTribeTestWithFoodBonus()
	{
		player.addToTribe(new HunterCard(1, "1", 2, true));
		player.addToTribe(new HunterCard(1, "2", 2, true));

		assertEquals(103, player.getFood());
	}

	@Test
	void addTribeTestWithoutFood()
	{
		player.addToTribe(new HunterCard(1, "1", 2, false));
		player.addToTribe(new HunterCard(1, "2", 2, true));

		assertEquals(102, player.getFood());
	}

	@Test
	void addToTribeBuildingEffect()
	{
		player.addToTribe(new BuildingCard(1, "b1", 0, 1, new SixDifferentCharacterSetFoodEffect()));
		player.addToTribe(new HunterCard(1, "1", 2, false));
		player.addToTribe(new HunterCard(1, "2", 2, true));

		assertEquals(102, player.getFood());
	}

	@Test
	void addingBuildingWithoutFood()
	{
		player.setFood(0);

		assertThrows(NotEnoughFoodException.class, () -> player.addToTribe(new BuildingCard(1, "b1", 1, 1, new Add25Points())));
	}

	@Test
	void spendFoodUpToNegativeAmountTest()
	{
		assertThrows(IllegalArgumentException.class, () -> player.spendFoodUpTo(-10));
	}

	@Test
	void spendFoodUpToCorrectTest()
	{
		assertEquals(10, player.spendFoodUpTo(10));
		assertEquals(90, player.getFood());
	}

	@Test
	void spendFoodUpToWithLowFood()
	{
		player.setFood(10);

		assertEquals(10, player.spendFoodUpTo(15));
		assertEquals(0, player.getFood());
	}

	@Test
	void shamanIconsTest()
	{
		player.addToTribe(new ShamanCard(1, "1", 2, 3));
		player.addToTribe(new ShamanCard(1, "1", 2, 1));

		assertEquals(4, player.getTotalShamanIcons());
	}
}

package it.polimi.ingsw.model;

import it.polimi.ingsw.exceptions.NotEnoughFoodException;
import it.polimi.ingsw.model.cards.building.onaddingcardeffect.SixDifferentCharacterSetFoodEffect;
import it.polimi.ingsw.model.cards.building.onendgameeffect.Add25Points;
import it.polimi.ingsw.model.cards.building.onendgameeffect.AddPPType;
import it.polimi.ingsw.model.cards.BuildingCard;
import it.polimi.ingsw.model.cards.character.BuilderCard;
import it.polimi.ingsw.model.cards.character.HunterCard;
import it.polimi.ingsw.model.cards.character.ShamanCard;
import it.polimi.ingsw.model.cards.visitors.character.BuilderCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static junit.framework.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PlayerTest {
    private Player player = new Player("123", "nick");

    /**
     * Setup before test
     */
    @BeforeEach
    void setup() {
        player.setFood(100);
        player.setPrestigePoint(100);
    }

    /**
     * Test spending food
     */
    @Test
    void spendFoodTest() {
        player.spendFood(10);
        assertEquals(90, player.getFood());
    }

    /**
     * Test gaining a building
     */
    @Test
    void getBuildingTest() {
        player.addToTribe(new BuildingCard(1, "1", 1, 0, new Add25Points()));
        player.addToTribe(new BuildingCard(1, "2", 3, 1, new AddPPType(1, new BuilderCollector())));
        player.addToTribe(new BuilderCard(1, "3", 2, 1, 2));

        assertEquals(2, player.getBuildings().size());
    }

    /**
     * Test the calculation of the final score
     */
    @Test
    void calculateFinalScoreTest() {
        player.addToTribe(new BuildingCard(1, "1", 1, 1, new Add25Points()));
        player.addToTribe(new BuildingCard(1, "2", 3, 1, new AddPPType(1, new BuilderCollector())));
        player.addToTribe(new BuilderCard(1, "3", 2, 1, 2));

        player.calculateFinalScore();
        assertEquals(130, player.getPrestigePoint());
    }


    /**
     * Test adding tribe with the food bonus
     */
    @Test
    void addTribeTestWithFoodBonus() {
        player.addToTribe(new HunterCard(1, "1", 2, true));
        player.addToTribe(new HunterCard(1, "2", 2, true));

        assertEquals(103, player.getFood());
    }

    /**
     * Test adding a tribe card without food
     */
    @Test
    void addTribeTestWithoutFood() {
        player.addToTribe(new HunterCard(1, "1", 2, false));
        player.addToTribe(new HunterCard(1, "2", 2, true));

        assertEquals(102, player.getFood());
    }

    /**
     * Test adding to tribe a building effect
     */
    @Test
    void addToTribeBuildingEffect() {
        player.addToTribe(new BuildingCard(1, "b1", 0, 1, new SixDifferentCharacterSetFoodEffect()));
        player.addToTribe(new HunterCard(1, "1", 2, false));
        player.addToTribe(new HunterCard(1, "2", 2, true));

        assertEquals(102, player.getFood());
    }


    /**
     * Test adding a building without food
     */
    @Test
    void addingBuildingWithoutFood() {
        player.setFood(0);

        assertThrows(NotEnoughFoodException.class, () -> player.addToTribe(new BuildingCard(1, "b1", 1, 1, new Add25Points())));
    }

    /**
     * Test spending food until a negative amount of food is reached
     */
    @Test
    void spendFoodUpToNegativeAmountTest() {
        assertThrows(IllegalArgumentException.class, () -> player.spendFoodUpTo(-10));
    }

    /**
     * Test spend food up to a certain quantity
     */
    @Test
    void spendFoodUpToCorrectTest() {
        assertEquals(10, player.spendFoodUpTo(10));
        assertEquals(90, player.getFood());
    }

    /**
     * Test spend food up to a certain quantity with low food
     */
    @Test
    void spendFoodUpToWithLowFood() {
        player.setFood(10);

        assertEquals(10, player.spendFoodUpTo(15));
        assertEquals(0, player.getFood());
    }

    /**
     * Testing shaman icons
     */
    @Test
    void shamanIconsTest() {
        player.addToTribe(new ShamanCard(1, "1", 2, 3));
        player.addToTribe(new ShamanCard(1, "1", 2, 1));

        assertEquals(4, player.getTotalShamanIcons());
    }
}

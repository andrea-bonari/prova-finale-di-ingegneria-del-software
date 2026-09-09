package it.polimi.ingsw.model;

import it.polimi.ingsw.model.cards.building.onEndTurnEffect;
import it.polimi.ingsw.model.cards.BuildingCard;
import it.polimi.ingsw.model.cards.TurnOrderCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static junit.framework.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TurnOrderCardTest {
    private TurnOrderCard toc;
    private Player player = new Player("1", "123");

    /**
     * Test setup
     */
    @BeforeEach
    void setup() {
        toc = new TurnOrderCard(new ArrayList<>(Arrays.asList(null, null)));

        player.setFood(10);
        player.setPrestigePoint(10);
    }

    /**
     * Test the application of a penalty
     */
    @Test
    void applyPenaltyTest() {
        toc.placeTotem(new Player("2", "123"));

        toc.placeTotem(player);

        assertEquals(9, player.getFood());
    }

    /**
     * Test placing a totem with no space
     */
    @Test
    void placeTotemCardWithNoSpace() {
        toc.placeTotem(new Player("2", "123"));
        toc.placeTotem(new Player("3", "123"));

        assertThrows(IllegalStateException.class, () -> toc.placeTotem(player));
    }

    /**
     * Test remove totems
     */
    @Test
    void removeTotemTest() {
        toc.placeTotem(player);
        toc.placeTotem(new Player("2", "123"));
        assertEquals(2, toc.getTurnOrder().size());

        toc.removeTotem(player);
        assertEquals(1, toc.getTurnOrder().size());
    }

    /**
     * Test placing totem with building effect
     */
    @Test
    void placeTotemBuildingEffectTest() {
        player.addToTribe(new BuildingCard(1, "12", 1, 2, new onEndTurnEffect(2)));

        toc.placeTotem(player);

        //12 = 10 - building cost w/o builder discount (1) + slot w/ bonus (1) + building effect (2)
        assertEquals(12, player.getFood());
    }

    /**
     * Test placing a totem without building effects
     */
    @Test
    void placeTotemBuildingNoEffectTest() {
        toc.placeTotem(new Player("2", "123"));
        player.addToTribe(new BuildingCard(1, "12", 1, 2, new onEndTurnEffect(2)));

        toc.placeTotem(player);

        //8 = 10 - building cost w/o builder discount (1) - last slot penalty (1)
        assertEquals(8, player.getFood());
    }
}

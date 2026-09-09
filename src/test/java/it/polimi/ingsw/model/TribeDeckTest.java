package it.polimi.ingsw.model;

import it.polimi.ingsw.model.cards.building.onendgameeffect.AddPPType;
import it.polimi.ingsw.model.cards.building.onEndRoundEffect;
import it.polimi.ingsw.model.cards.BuildingCard;
import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.model.cards.character.*;
import it.polimi.ingsw.model.cards.event.CavePaintingEventCard;
import it.polimi.ingsw.model.cards.event.HuntEventCard;
import it.polimi.ingsw.model.cards.event.ShamanRitualEventCard;
import it.polimi.ingsw.model.cards.event.SustenanceEventCard;
import it.polimi.ingsw.model.cards.OfferCard;
import it.polimi.ingsw.model.cards.visitors.character.InventorCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.Assert.*;

public class TribeDeckTest {
    private TribeDeck td;

    /**
     * Test setup
     */
    @BeforeEach
    void setup() {
        List<Card> cards = new ArrayList<>();

        cards.add(new ShamanCard(1, "c1", 2, 3));
        cards.add(new HunterCard(1, "c2", 2, true));
        cards.add(new BuildingCard(1, "b1", 2, 3, new onEndRoundEffect(new OfferCard(' ', 5, 0, 10, 0))));
        cards.add(new InventorCard(2, "c3", 2, InventorCard.InventorIconType.NECKLACE));
        cards.add(new GathererCard(2, "c4", 2));
        cards.add(new BuildingCard(2, "b2", 1, 2, new AddPPType(1, new InventorCollector())));
        cards.add(new BuilderCard(3, "c4", 2, 1, 0));
        cards.add(new ArtistCard(3, "c4", 2));
        cards.add(new ArtistCard(3, "c5", 3));
        cards.add(new ShamanRitualEventCard(1, "e1", false, 1, 2));
        cards.add(new HuntEventCard(1, "e2", false, 2));
        cards.add(new CavePaintingEventCard(2, "e3", false, 1, 2, 1));
        cards.add(new SustenanceEventCard(3, "e4", true, 4));


        td = new TribeDeck(cards, 2);
    }

    /**
     * Test drawing a building
     */
    @Test
    void buildingDrawTest() {
        assertEquals(1, td.drawBuildings(1).size());
        assertEquals(0, td.drawBuildings(3).size());
    }

    /**
     * Test drawing an empty tribe deck
     */
    @Test
    void drawEmptyTribeDeckTest() {
        td = new TribeDeck(new ArrayList<>(), 2);

        assertTrue(td.isEmpty());
        assertNull(td.draw());
    }
}
package it.polimi.ingsw.model;

import it.polimi.ingsw.model.cards.building.onendgameeffect.AddPPType;
import it.polimi.ingsw.model.cards.building.onEndRoundEffect;
import it.polimi.ingsw.model.cards.BuildingCard;
import it.polimi.ingsw.model.cards.character.*;
import it.polimi.ingsw.model.cards.OfferCard;
import it.polimi.ingsw.model.cards.visitors.character.ArtistCollector;
import it.polimi.ingsw.model.cards.visitors.character.BuilderCollector;
import it.polimi.ingsw.model.cards.visitors.character.InventorCollector;
import it.polimi.ingsw.model.cards.visitors.character.ShamanCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static junit.framework.Assert.assertEquals;

public class TribeTest {
    private Tribe tribe;

    /**
     * Test Setup
     */
    @BeforeEach
    void setup() {
        tribe = new Tribe();
    }

    /**
     * Test getting character size
     */
    @Test
    void getCharactersTest() {
        tribe.addCard(new ShamanCard(1, "c1", 2, 3));
        tribe.addCard(new HunterCard(1, "c2", 2, true));
        tribe.addCard(new BuildingCard(1, "b1", 2, 3, new onEndRoundEffect(new OfferCard(' ', 5, 0, 10, 0))));
        tribe.addCard(new InventorCard(1, "c3", 2, InventorCard.InventorIconType.NECKLACE));
        tribe.addCard(new GathererCard(1, "c4", 2));
        tribe.addCard(new BuildingCard(1, "b2", 1, 2, new AddPPType(1, new InventorCollector())));
        tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));
        tribe.addCard(new ArtistCard(1, "c4", 2));

        assertEquals(6, tribe.getCharacters().size());
    }

    /**
     * Test getting buildings size
     */
    @Test
    void getBuildingsTest() {
        tribe.addCard(new ShamanCard(1, "c1", 2, 3));
        tribe.addCard(new HunterCard(1, "c2", 2, true));
        tribe.addCard(new BuildingCard(1, "b1", 2, 3, new onEndRoundEffect(new OfferCard(' ', 5, 0, 10, 0))));
        tribe.addCard(new InventorCard(1, "c3", 2, InventorCard.InventorIconType.NECKLACE));
        tribe.addCard(new GathererCard(1, "c4", 2));
        tribe.addCard(new BuildingCard(1, "b2", 1, 2, new AddPPType(1, new InventorCollector())));
        tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));
        tribe.addCard(new ArtistCard(1, "c4", 2));

        assertEquals(2, tribe.getBuildings().size());
    }

    /**
     * Test count characters with no characters of such type
     */
    @Test
    void countCharacterTestWithNoType() {
        tribe.addCard(new ShamanCard(1, "c1", 2, 3));
        tribe.addCard(new HunterCard(1, "c2", 2, true));
        tribe.addCard(new BuildingCard(1, "b1", 2, 3, new onEndRoundEffect(new OfferCard(' ', 5, 0, 10, 0))));
        tribe.addCard(new InventorCard(1, "c3", 2, InventorCard.InventorIconType.NECKLACE));
        tribe.addCard(new GathererCard(1, "c4", 2));
        tribe.addCard(new BuildingCard(1, "b2", 1, 2, new AddPPType(1, new InventorCollector())));
        tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));

        assertEquals(0, tribe.countCharacterType(new ArtistCollector()));
    }

    /**
     * Test counting characters with only buildings
     */
    @Test
    void countCharacterWithOnlyBuildingsTest() {
        tribe.addCard(new BuildingCard(1, "b1", 2, 3, new onEndRoundEffect(new OfferCard(' ', 5, 0, 10, 0))));
        tribe.addCard(new BuildingCard(1, "b2", 1, 2, new AddPPType(1, new InventorCollector())));

        assertEquals(0, tribe.countCharacterType(new BuilderCollector()));
    }


    /**
     * Test getting empty character list if the type does not match any type
     */
    @Test
    void getEmptyCharacterTypeListTest() {
        tribe.addCard(new ShamanCard(1, "c1", 2, 3));
        tribe.addCard(new BuildingCard(1, "b1", 2, 3, new onEndRoundEffect(new OfferCard(' ', 5, 0, 10, 0))));
        tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));

        assertEquals(0, tribe.getCharacterType(new InventorCollector()).size());
    }

    /**
     * Test getting character type list
     */
    @Test
    void getCharacterTypeListTest() {
        tribe.addCard(new ShamanCard(1, "c1", 2, 3));
        tribe.addCard(new ShamanCard(1, "c2", 2, 2));
        tribe.addCard(new BuildingCard(1, "b1", 2, 3, new onEndRoundEffect(new OfferCard(' ', 5, 0, 10, 0))));
        tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));

        assertEquals(2, tribe.getCharacterType(new ShamanCollector()).size());
    }


    /**
     * Test builder discount
     */
    @Test
    void getBuilderDiscount() {
        tribe.addCard(new ShamanCard(1, "c1", 2, 3));
        tribe.addCard(new BuilderCard(1, "c2", 2, 2, 1));
        tribe.addCard(new InventorCard(1, "c3", 2, InventorCard.InventorIconType.NECKLACE));
        tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));

        assertEquals(3, tribe.getBuilderDiscount());
    }


    /**
     * Test getting total shaman icons
     */
    @Test
    void getTotalShamanIconTest() {
        tribe.addCard(new ShamanCard(1, "c1", 2, 3));
        tribe.addCard(new ShamanCard(1, "c2", 2, 1));
        tribe.addCard(new BuildingCard(1, "b2", 1, 2, new AddPPType(1, new InventorCollector())));
        tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));

        assertEquals(4, tribe.getTotalShamanIcons());
    }


    /**
     * Test getting calculate test
     */
    @Test
    void calculateScoreTest() {
        tribe.addCard(new ShamanCard(1, "c1", 2, 3));
        tribe.addCard(new HunterCard(1, "c2", 2, true));
        tribe.addCard(new BuildingCard(1, "b1", 2, 3, new onEndRoundEffect(new OfferCard(' ', 5, 0, 10, 0))));
        tribe.addCard(new InventorCard(1, "c3", 2, InventorCard.InventorIconType.NECKLACE));
        tribe.addCard(new BuildingCard(1, "b2", 1, 2, new AddPPType(1, new InventorCollector())));
        tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));
        tribe.addCard(new InventorCard(1, "c5", 2, InventorCard.InventorIconType.BREAD));

        //6 = #inventor (2) * #different icons type (2) + #artists pair * 10 (0) + prestige point (2+3+0)
        assertEquals(9, tribe.calculateScore());
    }
}
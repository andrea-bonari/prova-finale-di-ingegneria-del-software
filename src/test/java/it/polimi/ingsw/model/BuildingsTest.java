package it.polimi.ingsw.model;

import it.polimi.ingsw.dtos.DTOMapper;
import it.polimi.ingsw.model.cards.building.onaddingcardeffect.FoodPerInventorPair;
import it.polimi.ingsw.model.cards.building.onaddingcardeffect.SixDifferentCharacterSetFoodEffect;
import it.polimi.ingsw.model.cards.building.onendgameeffect.Add25Points;
import it.polimi.ingsw.model.cards.building.onendgameeffect.AddPPType;
import it.polimi.ingsw.model.cards.building.onendgameeffect.DoubleBuilderPP;
import it.polimi.ingsw.model.cards.building.onendgameeffect.SixDifferentCharacterSetPPEffect;
import it.polimi.ingsw.model.cards.building.oneventcard.*;
import it.polimi.ingsw.model.cards.building.onEndRoundEffect;
import it.polimi.ingsw.model.cards.building.onEndTurnEffect;
import it.polimi.ingsw.model.cards.BuildingCard;
import it.polimi.ingsw.model.cards.character.*;
import it.polimi.ingsw.model.cards.event.CavePaintingEventCard;
import it.polimi.ingsw.model.cards.event.HuntEventCard;
import it.polimi.ingsw.model.cards.event.ShamanRitualEventCard;
import it.polimi.ingsw.model.cards.event.SustenanceEventCard;
import it.polimi.ingsw.model.cards.OfferCard;
import it.polimi.ingsw.model.cards.visitors.character.GathererCollector;
import it.polimi.ingsw.model.cards.visitors.character.HunterCollector;
import it.polimi.ingsw.model.cards.visitors.character.ShamanCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BuildingsTest {
    private Player p;

    private InventorCard createInventor(InventorCard.InventorIconType type) {
        return new InventorCard(1, "", 2, type);
    }

    @BeforeEach
    void init() {
        p = new Player("P1", "P1");
    }

    //ON END GAME EFFECTS
    @Test
    void add25PointsTest() {
        p.addToTribe(new BuildingCard(1, "", 0, 0, new Add25Points()));
        p.calculateFinalScore();

        assertEquals(25, p.getPrestigePoint(), "Player must have 25 prestige points");
    }

    @Test
    void addPPTypeTestWithOnlyOneTypeInTribe() {
        for (int i = 0; i < 5; i++)
            p.addToTribe(new GathererCard(1, "id" + i, 2));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new AddPPType(2, new GathererCollector())));
        p.calculateFinalScore();

        assertEquals(10, p.getPrestigePoint(), "Player must have (5*2) prestige points");
    }

    @Test
    void addPPTypeTestWithDifferentTypeInTribe() {
        for (int i = 0; i < 5; i++)
            p.addToTribe(new GathererCard(1, "G" + i, 2));

        for (int i = 0; i < 3; i++)
            p.addToTribe(new ShamanCard(1, "A" + i, 2, 0));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new AddPPType(2, new GathererCollector())));
        p.addToTribe(new BuildingCard(1, "", 0, 0, new AddPPType(1, new ShamanCollector())));
        p.calculateFinalScore();

        assertEquals(13, p.getPrestigePoint(), "Player must have (5*2)+(3*1) prestige points");
    }

    @Test
    void doubleBuilderPPTestWithNoBuilder() {
        for (int i = 0; i < 5; i++)
            p.addToTribe(new GathererCard(1, "G" + i, 2));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new DoubleBuilderPP()));
        p.calculateFinalScore();

        assertEquals(0, p.getPrestigePoint(), "Player must have 0 prestige points");
    }

    @Test
    void doubleBuilderPPTestWithBuilders1() {
        for (int i = 0; i < 5; i++)
            p.addToTribe(new BuilderCard(1, "B" + i, 2, 0, 1));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new DoubleBuilderPP()));
        p.calculateFinalScore();

        assertEquals(15, p.getPrestigePoint(), "Player must have 5+(5*2) prestige points");
    }

    @Test
    void doubleBuilderPPTestWithBuilders2() {
        for (int i = 0; i < 5; i++)
            p.addToTribe(new BuilderCard(1, "B" + i, 2, 0, 1));

        for (int i = 0; i < 3; i++)
            p.addToTribe(new ShamanCard(1, "A" + i, 2, 0));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new DoubleBuilderPP()));
        p.calculateFinalScore();

        assertEquals(15, p.getPrestigePoint(), "Player must have 5+(5*2) prestige points");
    }

    @Test
    void differentCharacterSetPPTest1() {
        p.addToTribe(new ArtistCard(1, "", 2));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new GathererCard(1, "", 2));
        p.addToTribe(new HunterCard(1, "", 2, true));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE)); //+1
        p.addToTribe(new ShamanCard(1, "", 2, 2));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetPPEffect()));
        p.calculateFinalScore();

        assertEquals(7, p.getPrestigePoint(), "Player must have 1+(1 set*6) prestige points");
    }

    @Test
    void differentCharacterSetPPTest2() {
        p.addToTribe(new ArtistCard(1, "", 2));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new GathererCard(1, "", 2));
        p.addToTribe(new HunterCard(1, "", 2, true));
        p.addToTribe(new ShamanCard(1, "", 2, 2));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetPPEffect()));
        p.calculateFinalScore();

        assertEquals(0, p.getPrestigePoint(), "Player must have 0 prestige points");
    }

    @Test
    void differentCharacterSetPPTest3() {
        p.addToTribe(new ArtistCard(1, "", 2));
        p.addToTribe(new ArtistCard(1, "", 2)); //+10 (# of artist/2)*10
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new GathererCard(1, "", 2));
        p.addToTribe(new HunterCard(1, "", 2, true));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE)); //+2 (# different icons * # inventors)
        p.addToTribe(new ShamanCard(1, "", 2, 2));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new GathererCard(1, "", 2));
        p.addToTribe(new HunterCard(1, "", 2, true));
        p.addToTribe(new ShamanCard(1, "", 2, 2));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetPPEffect()));
        p.calculateFinalScore();

        assertEquals(24, p.getPrestigePoint(), "Player must have 2+10+(2 sets*6) prestige points");
    }

    @Test
    void differentCharacterSettPPTest4() {
        p.addToTribe(new ArtistCard(1, "", 2));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new GathererCard(1, "", 2));
        p.addToTribe(new HunterCard(1, "", 2, true));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE)); //+1
        p.addToTribe(new ShamanCard(1, "", 2, 2));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetPPEffect()));
        p.calculateFinalScore();

        assertEquals(7, p.getPrestigePoint(), "Player must have 1+(1 set*6) prestige points");
    }

    //ON END TURN (useless)
    @Test
    void onEndTurnTest() {
        BuildingCard building = new BuildingCard(1, "", 0, 0, new onEndTurnEffect(1));

        building.getEffect().onEndTurn(p, true);

        assertEquals(1, p.getFood(), "Player must have 1 of food");
    }

    //ON END ROUND (also useless)
    @Test
    void onEndRoundTest() {
        OfferCard oc = new OfferCard(' ', 0, 1, 1, 1);
        BuildingCard building = new BuildingCard(1, "", 0, 0, new onEndRoundEffect(oc));

        assertEquals(DTOMapper.toDTO(oc), building.getEffect().onEndRound(), "Building must return a DTO");
    }

    //ON ADDING CARD
    @Test
    void foodInventorPairWithNoCardsBeforeTest1() {
        p.addToTribe(new BuildingCard(1, "", 0, 0, new FoodPerInventorPair()));

        assertEquals(0, p.getFood(), "Player must have 0 of food");

    }

    @Test
    void foodInventorPairWithNoCardsBeforeTest2() {
        p.addToTribe(new BuildingCard(1, "", 0, 0, new FoodPerInventorPair()));

        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));

        assertEquals(3, p.getFood(), "Player must have (1 pair*3) of food");
    }

    @Test
    void foodInventorPairWithNoCardsBeforeTest3() {
        p.addToTribe(new BuildingCard(1, "", 0, 0, new FoodPerInventorPair()));

        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(createInventor(InventorCard.InventorIconType.BOAT));

        assertEquals(0, p.getFood(), "Player must have 0 of food");
    }

    @Test
    void foodInventorPairWithCardsBeforeTest1() {
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new FoodPerInventorPair()));

        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));

        assertEquals(3, p.getFood(), "Player must have 3 of food");
    }

    @Test
    void foodInventorPairWithCardsBeforeTest2() {
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(createInventor(InventorCard.InventorIconType.BOAT));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new FoodPerInventorPair()));

        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(createInventor(InventorCard.InventorIconType.BOAT));

        assertEquals(6, p.getFood(), "Player must have 6 of food");
    }

    @Test
    void foodInventorPairWithCardsBeforeTest3() {
        p.addToTribe(new GathererCard(1, "", 1));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new FoodPerInventorPair()));

        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(createInventor(InventorCard.InventorIconType.BOAT));

        assertEquals(3, p.getFood(), "Player must have 3 of food");
    }

    @Test
    void differentCharacterSetFoodNoCardBeforeTest1() {
        p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetFoodEffect()));

        p.addToTribe(new ArtistCard(1, "", 2));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));

        assertEquals(0, p.getFood(), "Player must have 0 of food");
    }

    @Test
    void differentCharacterSetFoodNoCardBeforeTest2() {
        p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetFoodEffect()));

        p.addToTribe(new ArtistCard(1, "", 2));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new GathererCard(1, "", 2));
        p.addToTribe(new HunterCard(1, "", 2, false));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(new ShamanCard(1, "", 2, 2));

        assertEquals(5, p.getFood(), "Player must have (1 sets*5) of food");
    }

    @Test
    void differentCharacterSetFoodNoCardBeforeTest3() {
        p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetFoodEffect()));

        assertEquals(0, p.getFood(), "Player must have 0 of food");
    }

    @Test
    void differentCharacterSetFoodWithCardBeforeTest1() {
        p.addToTribe(new ArtistCard(1, "", 2));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new GathererCard(1, "", 2));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetFoodEffect()));

        assertEquals(0, p.getFood(), "Player must have 0 of food");
    }

    @Test
    void differentCharacterSetFoodWithCardBeforeTest2() {
        p.addToTribe(new ArtistCard(1, "", 2));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new GathererCard(1, "", 2));
        p.addToTribe(new HunterCard(1, "", 2, false));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(new ShamanCard(1, "", 2, 2));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetFoodEffect()));

        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));

        assertEquals(0, p.getFood(), "Player must have 0 of food");
    }

    @Test
    void differentCharacterSetFoodWithCardBeforeTest3() {
        p.addToTribe(new ArtistCard(1, "", 2));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new GathererCard(1, "", 2));
        p.addToTribe(new HunterCard(1, "", 2, false));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(new ShamanCard(1, "", 2, 2));

        p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetFoodEffect()));

        p.addToTribe(new ArtistCard(1, "", 2));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new GathererCard(1, "", 2));
        p.addToTribe(new HunterCard(1, "", 2, false));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(new ShamanCard(1, "", 2, 2));
        p.addToTribe(new ArtistCard(1, "", 2));
        p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
        p.addToTribe(new GathererCard(1, "", 2));
        p.addToTribe(new HunterCard(1, "", 2, false));
        p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
        p.addToTribe(new ShamanCard(1, "", 2, 2));

        assertEquals(10, p.getFood(), "Player must have (2 sets*5) of food");
    }

    //ON EVENT
    @Test
    void onHuntEventEffectTest() {
        Game game = new Game();
        game.addPlayer(p);

        p.addToTribe(new HunterCard(1, "H1", 2, false));
        p.addToTribe(new HunterCard(1, "H2", 2, false));

        p.addToTribe(new BuildingCard(1, "B1", 0, 0, new onHuntingEventEffect()));

        HuntEventCard huntEvent = new HuntEventCard(1, "", false, 2);
        huntEvent.resolve(game);

        assertEquals(3, p.getFood(), "Player must have 3 food"); //1 from event + #hunter from building
        assertEquals(6, p.getPrestigePoint(), "Player must have 6 prestige points"); //#hunter*prestigePerHunter from effect + #hunter from building
    }

    @Test
    void onPaintingEventEffectTest1() {
        Game game = new Game();
        game.addPlayer(p);

        p.addToTribe(new ArtistCard(1, "A1", 2));
        p.addToTribe(new ArtistCard(1, "A2", 2));

        p.addToTribe(new BuildingCard(1, "B1", 0, 0, new onPaintingEventEffect()));

        CavePaintingEventCard paintEvent = new CavePaintingEventCard(1, "", false, 2, 3, 5);
        paintEvent.resolve(game);

        assertEquals(2, p.getFood(), "Player must have 2 food"); //#artist from building
        assertEquals(6, p.getPrestigePoint(), "Player must have 6 prestige points"); //#artist*prestigePerArtist from effect
    }

    @Test
    void onPaintingEventEffectTest2() {
        Game game = new Game();
        game.addPlayer(p);

        p.addToTribe(new ArtistCard(1, "A1", 2));
        p.addToTribe(new ArtistCard(1, "A2", 2));

        p.addToTribe(new BuildingCard(1, "B1", 0, 0, new onPaintingEventEffect()));

        CavePaintingEventCard paintEvent = new CavePaintingEventCard(1, "", false, 3, 3, 5);
        paintEvent.resolve(game);

        assertEquals(2, p.getFood(), "Player must have 2 food"); //#artist from building
        assertEquals(-5, p.getPrestigePoint(), "Player must have -5 prestige points"); //penalty from effect
    }

    @Test
    void onShamanEventThreeStarEffectTest() {
        Game game = new Game();
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p);
        game.addPlayer(p2);

        p.addToTribe(new BuildingCard(1, "B1", 0, 0, new onShamanEventThreeStarsEffect()));

        p2.addToTribe(new ShamanCard(1, "S1", 2, 2));

        ShamanRitualEventCard shamanEvent = new ShamanRitualEventCard(1, "", false, 5, 5);
        shamanEvent.resolve(game);

        assertEquals(5, p.getPrestigePoint(), "Player1 must have 5 prestige points"); //reward
        assertEquals(-5, p2.getPrestigePoint(), "Player2 must have -5 prestige points"); //penalty from effect
    }

    @Test
    void onShamanEventDoublePPEffectTest1() {
        Game game = new Game();
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p);
        game.addPlayer(p2);

        p.addToTribe(new ShamanCard(1, "S1", 2, 3));
        p.addToTribe(new BuildingCard(1, "B1", 0, 0, new onShamanEventDoublePrestige()));

        p2.addToTribe(new ShamanCard(1, "S1", 2, 2));

        ShamanRitualEventCard shamanEvent = new ShamanRitualEventCard(1, "", false, 5, 5);
        shamanEvent.resolve(game);

        assertEquals(10, p.getPrestigePoint(), "Player1 must have ? prestige points"); //reward*2 (no tie)
        assertEquals(-5, p2.getPrestigePoint(), "Player2 must have ? prestige points"); //penalty from effect
    }

    @Test
    void onShamanEventDoublePPEffectTest2() {
        Game game = new Game();
        Player p2 = new Player("P2", "P2");
        Player p3 = new Player("P3", "P3");

        game.addPlayer(p);
        game.addPlayer(p2);
        game.addPlayer(p3);

        p.addToTribe(new ShamanCard(1, "S1", 2, 2));
        p2.addToTribe(new ShamanCard(1, "S1", 2, 2));

        p.addToTribe(new BuildingCard(1, "B1", 0, 0, new onShamanEventDoublePrestige()));

        ShamanRitualEventCard shamanEvent = new ShamanRitualEventCard(1, "", false, 5, 5);
        shamanEvent.resolve(game);

        assertEquals(5, p.getPrestigePoint(), "Player1 must have 5 prestige points"); //reward (tie)
        assertEquals(5, p2.getPrestigePoint(), "Player2 must have 5 prestige points"); //reward (tie)
    }

    @Test
    void onShamanEventNoPenaltyEffectTest1() {
        Game game = new Game();
        Player p2 = new Player("P2", "P2");

        game.addPlayer(p);
        game.addPlayer(p2);

        p.addToTribe(new BuildingCard(1, "B1", 0, 0, new onShamanEventNoPenaltyEffect()));

        p2.addToTribe(new ShamanCard(1, "S1", 2, 2));

        ShamanRitualEventCard shamanEvent = new ShamanRitualEventCard(1, "", false, 5, 5);
        shamanEvent.resolve(game);

        assertEquals(0, p.getPrestigePoint(), "Player1 must have 0 prestige points");
        assertEquals(5, p2.getPrestigePoint(), "Player2 must have 5 prestige points");
    }

    @Test
    void onShamanEventNoPenaltyEffectTest2() {
        Game game = new Game();
        Player p2 = new Player("P2", "P2");
        Player p3 = new Player("P3", "P3");

        game.addPlayer(p);
        game.addPlayer(p2);
        game.addPlayer(p3);

        p.addToTribe(new ShamanCard(1, "S1", 2, 2));
        p2.addToTribe(new ShamanCard(1, "S1", 2, 2));
        p3.addToTribe(new ShamanCard(1, "S1", 2, 3));

        p.addToTribe(new BuildingCard(1, "B1", 0, 0, new onShamanEventNoPenaltyEffect()));

        ShamanRitualEventCard shamanEvent = new ShamanRitualEventCard(1, "", false, 5, 5);
        shamanEvent.resolve(game);

        assertEquals(0, p.getPrestigePoint(), "Player1 must have 0 prestige points");
        assertEquals(-5, p2.getPrestigePoint(), "Player2 must have -5 prestige points");
    }

    @Test
    void onSustenanceEventEffectTest1() {
        Game game = new Game();

        game.addPlayer(p);
        p.setFood(1);

        p.addToTribe(new HunterCard(1, "H1", 2, false));
        p.addToTribe(new HunterCard(1, "H2", 2, false));
        p.addToTribe(new HunterCard(1, "H3", 2, false));

        p.addToTribe(new BuildingCard(1, "B1", 0, 0, new onSustenanceEventEffect(new HunterCollector())));

        SustenanceEventCard sustenanceEvent = new SustenanceEventCard(1, "", false, 2);
        sustenanceEvent.resolve(game);

        assertEquals(1, p.getFood(), "Player must have 1 food"); //discount is equals to the #character
    }

    @Test
    void onSustenanceEventEffectTest2() {
        Game game = new Game();

        game.addPlayer(p);
        p.setFood(1);

        p.addToTribe(new HunterCard(1, "H1", 2, false));
        p.addToTribe(new HunterCard(1, "H2", 2, false));
        p.addToTribe(new HunterCard(1, "H3", 2, false));
        p.addToTribe(new HunterCard(1, "H4", 2, false));

        p.addToTribe(new ArtistCard(1, "H3", 2));
        p.addToTribe(new ArtistCard(1, "H3", 2));

        p.addToTribe(new BuildingCard(1, "B1", 0, 0, new onSustenanceEventEffect(new HunterCollector())));

        SustenanceEventCard sustenanceEvent = new SustenanceEventCard(1, "", false, 2);
        sustenanceEvent.resolve(game);

        assertEquals(0, p.getFood(), "Player must have 0 food"); //all food spent #characters(6)-effect(4)>1
        assertEquals(-2, p.getPrestigePoint(), "Player must have -2 prestige points"); //1*penalty(2)
    }

    @Test
    void onSustenanceEventEffectTest3() {
        Game game = new Game();

        game.addPlayer(p);
        p.setFood(1);

        p.addToTribe(new HunterCard(1, "H1", 2, false));
        p.addToTribe(new HunterCard(1, "H2", 2, false));
        p.addToTribe(new HunterCard(1, "H3", 2, false));

        p.addToTribe(new GathererCard(1, "G1", 2));

        p.addToTribe(new ArtistCard(1, "H3", 2));
        p.addToTribe(new ArtistCard(1, "H3", 2));

        p.addToTribe(new BuildingCard(1, "B1", 0, 0, new onSustenanceEventEffect(new HunterCollector())));

        SustenanceEventCard sustenanceEvent = new SustenanceEventCard(1, "", false, 2);
        sustenanceEvent.resolve(game);

        assertEquals(1, p.getFood(), "Player must have 1 food"); //all food spent #characters(7)-effect(4)-gatherers(1*3)>1
    }
}
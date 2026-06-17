package it.polimi.ingsw.Model;

import it.polimi.ingsw.DTOs.DTOMapper;
import it.polimi.ingsw.Model.Cards.Building.OnAddingCardEffect.FoodPerInventorPair;
import it.polimi.ingsw.Model.Cards.Building.OnAddingCardEffect.SixDifferentCharacterSetFoodEffect;
import it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect.Add25Points;
import it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect.AddPPType;
import it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect.DoubleBuilderPP;
import it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect.SixDifferentCharacterSetPPEffect;
import it.polimi.ingsw.Model.Cards.Building.onEndRoundEffect;
import it.polimi.ingsw.Model.Cards.Building.onEndTurnEffect;
import it.polimi.ingsw.Model.Cards.BuildingCard;
import it.polimi.ingsw.Model.Cards.Character.*;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.GathererCollector;
import it.polimi.ingsw.Model.Cards.Visitors.Character.ShamanCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BuildingsTest
{
	private Player p;

	private final ArtistCard artist=new ArtistCard(1, "", 2);
	private final BuilderCard builder=new BuilderCard(1, "", 2, 1, 1);
	private final GathererCard gatherer=new GathererCard(1, "", 2);
	private final HunterCard hunter=new HunterCard(1, "", 2, true);
	private final InventorCard inventor=createInventor(InventorCard.InventorIconType.NECKLACE);
	private final ShamanCard shaman=new ShamanCard(1, "", 2, 2);

	private InventorCard createInventor(InventorCard.InventorIconType type)
	{
		return new InventorCard(1, "", 2, type);
	}

	@BeforeEach
	void init()
	{
		p=new Player("", "");
		p.addFood(100);
		p.addPrestige(100);
	}

	//ON END GAME EFFECTS
	@Test
	void add25PointsTest()
	{
		p.addToTribe(new BuildingCard(1, "", 0, 0, new Add25Points()));
		p.calculateFinalScore();

		assertEquals(125, p.getPrestigePoint(), "Player must have 100+25 prestige points");
	}

	@Test
	void addPPTypeTestWithOnlyOneTypeInTribe()
	{
		for(int i=0; i<5; i++)
			p.addToTribe(new GathererCard(1, "id"+i, 2));

		p.addToTribe(new BuildingCard(1, "", 0, 0, new AddPPType(2, new GathererCollector())));
		p.calculateFinalScore();

		assertEquals(110, p.getPrestigePoint(), "Player must have 100+(5*2) prestige points");
	}

	@Test
	void addPPTypeTestWithDifferentTypeInTribe()
	{
		for(int i=0; i<5; i++)
			p.addToTribe(new GathererCard(1, "G"+i, 2));

		for(int i=0; i<3; i++)
			p.addToTribe(new ShamanCard(1, "A"+i, 2, 0));

		p.addToTribe(new BuildingCard(1, "", 0, 0, new AddPPType(2, new GathererCollector())));
		p.addToTribe(new BuildingCard(1, "", 0, 0, new AddPPType(1, new ShamanCollector())));
		p.calculateFinalScore();

		assertEquals(113, p.getPrestigePoint(), "Player must have 100+(5*2)+(3*1) prestige points");
	}

	@Test
	void doubleBuilderPPTestWithNoBuilder()
	{
		for(int i=0; i<5; i++)
			p.addToTribe(new GathererCard(1, "G"+i, 2));

		p.addToTribe(new BuildingCard(1, "", 0, 0, new DoubleBuilderPP()));
		p.calculateFinalScore();

		assertEquals(100, p.getPrestigePoint(), "Player must have 100 prestige points");
	}

	@Test
	void doubleBuilderPPTestWithBuilders1()
	{
		for(int i=0; i<5; i++)
			p.addToTribe(new BuilderCard(1, "B"+i, 2, 0, 1));

		p.addToTribe(new BuildingCard(1, "", 0, 0, new DoubleBuilderPP()));
		p.calculateFinalScore();

		assertEquals(115, p.getPrestigePoint(), "Player must have 100+5+(5*2) prestige points");
	}

	@Test
	void doubleBuilderPPTestWithBuilders2()
	{
		for(int i=0; i<5; i++)
			p.addToTribe(new BuilderCard(1, "B"+i, 2, 0, 1));

		for(int i=0; i<3; i++)
			p.addToTribe(new ShamanCard(1, "A"+i, 2, 0));

		p.addToTribe(new BuildingCard(1, "", 0, 0, new DoubleBuilderPP()));
		p.calculateFinalScore();

		assertEquals(115, p.getPrestigePoint(), "Player must have 100+5+(5*2) prestige points");
	}

	@Test
	void differentCharacterSetPPTest1()
	{
		p.addToTribe(new ArtistCard(1, "", 2));
		p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
		p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
		p.addToTribe(new GathererCard(1, "", 2));
		p.addToTribe(new HunterCard(1, "", 2, true));
		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE)); //+1
		p.addToTribe(new ShamanCard(1, "", 2, 2));

		p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetPPEffect()));
		p.calculateFinalScore();

		assertEquals(107, p.getPrestigePoint(), "Player must have 100+1+(1 set*6) prestige points");
	}

	@Test
	void differentCharacterSetPPTest2()
	{
		p.addToTribe(new ArtistCard(1, "", 2));
		p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
		p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
		p.addToTribe(new GathererCard(1, "", 2));
		p.addToTribe(new HunterCard(1, "", 2, true));
		p.addToTribe(new ShamanCard(1, "", 2, 2));

		p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetPPEffect()));
		p.calculateFinalScore();

		assertEquals(100, p.getPrestigePoint(), "Player must have 100 prestige points");
	}

	@Test
	void differentCharacterSetPPTest3()
	{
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

		assertEquals(124, p.getPrestigePoint(), "Player must have 100+2+10+(2 sets*6) prestige points");
	}

	@Test
	void differentCharacterSettPPTest4()
	{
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

		assertEquals(107, p.getPrestigePoint(), "Player must have 100+1+(1 set*6) prestige points");
	}

	//ON END TURN (useless)
	@Test
	void onEndTurnTest()
	{
		BuildingCard building=new BuildingCard(1, "", 0, 0, new onEndTurnEffect(1));

		building.getEffect().onEndTurn(p, true);

		assertEquals(101, p.getFood(), "Player must have 101 of food");
	}

	//ON END ROUND (also useless)
	@Test
	void onEndRoundTest()
	{
		OfferCard oc=new OfferCard(' ', 0, 1, 1, 1);
		BuildingCard building=new BuildingCard(1, "", 0, 0, new onEndRoundEffect(oc));

		assertEquals(DTOMapper.toDTO(oc), building.getEffect().onEndRound(), "Building must return a DTO");
	}

	//ON ADDING CARD
	@Test
	void foodInventorPairWithNoCardsBeforeTest1()
	{
		p.addToTribe(new BuildingCard(1, "", 0, 0, new FoodPerInventorPair()));

		assertEquals(100, p.getFood(), "Player must have 100 of food");

	}

	@Test
	void foodInventorPairWithNoCardsBeforeTest2()
	{
		p.addToTribe(new BuildingCard(1, "", 0, 0, new FoodPerInventorPair()));

		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));

		assertEquals(103, p.getFood(), "Player must have 100+(1 pair*3) of food");
	}

	@Test
	void foodInventorPairWithNoCardsBeforeTest3()
	{
		p.addToTribe(new BuildingCard(1, "", 0, 0, new FoodPerInventorPair()));

		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
		p.addToTribe(createInventor(InventorCard.InventorIconType.BOAT));

		assertEquals(100, p.getFood(), "Player must have 100 of food");
	}

	@Test
	void foodInventorPairWithCardsBeforeTest1()
	{
		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));

		p.addToTribe(new BuildingCard(1, "", 0, 0, new FoodPerInventorPair()));

		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));

		assertEquals(103, p.getFood(), "Player must have 103 of food");
	}

	@Test
	void foodInventorPairWithCardsBeforeTest2()
	{
		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
		p.addToTribe(createInventor(InventorCard.InventorIconType.BOAT));

		p.addToTribe(new BuildingCard(1, "", 0, 0, new FoodPerInventorPair()));

		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
		p.addToTribe(createInventor(InventorCard.InventorIconType.BOAT));

		assertEquals(106, p.getFood(), "Player must have 103 of food");
	}

	@Test
	void foodInventorPairWithCardsBeforeTest3()
	{
		p.addToTribe(new GathererCard(1, "", 1));

		p.addToTribe(new BuildingCard(1, "", 0, 0, new FoodPerInventorPair()));

		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
		p.addToTribe(createInventor(InventorCard.InventorIconType.BOAT));

		assertEquals(103, p.getFood(), "Player must have 103 of food");
	}

	@Test
	void differentCharacterSetFoodNoCardBeforeTest1()
	{
		p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetFoodEffect()));

		p.addToTribe(new ArtistCard(1, "", 2));
		p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
		p.addToTribe(new BuilderCard(1, "", 2, 1, 0));

		assertEquals(100, p.getFood(), "Player must have 100 of food");
	}

	@Test
	void differentCharacterSetFoodNoCardBeforeTest2()
	{
		p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetFoodEffect()));

		p.addToTribe(new ArtistCard(1, "", 2));
		p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
		p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
		p.addToTribe(new GathererCard(1, "", 2));
		p.addToTribe(new HunterCard(1, "", 2, false));
		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
		p.addToTribe(new ShamanCard(1, "", 2, 2));

		assertEquals(105, p.getFood(), "Player must have 100+(1 sets*5) of food");
	}

	@Test
	void differentCharacterSetFoodNoCardBeforeTest3()
	{
		p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetFoodEffect()));

		assertEquals(100, p.getFood(), "Player must have 100 of food");
	}

	@Test
	void differentCharacterSetFoodWithCardBeforeTest1()
	{
		p.addToTribe(new ArtistCard(1, "", 2));
		p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
		p.addToTribe(new GathererCard(1, "", 2));

		p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetFoodEffect()));

		assertEquals(100, p.getFood(), "Player must have 100 of food");
	}

	@Test
	void differentCharacterSetFoodWithCardBeforeTest2()
	{
		p.addToTribe(new ArtistCard(1, "", 2));
		p.addToTribe(new BuilderCard(1, "", 2, 1, 0));
		p.addToTribe(new GathererCard(1, "", 2));
		p.addToTribe(new HunterCard(1, "", 2, false));
		p.addToTribe(createInventor(InventorCard.InventorIconType.NECKLACE));
		p.addToTribe(new ShamanCard(1, "", 2, 2));

		p.addToTribe(new BuildingCard(1, "", 0, 0, new SixDifferentCharacterSetFoodEffect()));

		p.addToTribe(new BuilderCard(1, "", 2, 1, 0));

		assertEquals(100, p.getFood(), "Player must have 100 of food");
	}

	@Test
	void differentCharacterSetFoodWithCardBeforeTest3()
	{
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

		assertEquals(110, p.getFood(), "Player must have 100+(2 sets*5) of food");
	}
}
package it.polimi.ingsw.Model;

import it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect.AddPPType;
import it.polimi.ingsw.Model.Cards.Building.onEndRoundEffect;
import it.polimi.ingsw.Model.Cards.BuildingCard;
import it.polimi.ingsw.Model.Cards.Character.*;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.ArtistCollector;
import it.polimi.ingsw.Model.Cards.Visitors.Character.BuilderCollector;
import it.polimi.ingsw.Model.Cards.Visitors.Character.InventorCollector;
import it.polimi.ingsw.Model.Cards.Visitors.Character.ShamanCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static junit.framework.Assert.assertEquals;

public class TribeTest
{
	private Tribe tribe;

	@BeforeEach
	void setup()
	{
		tribe=new Tribe();
	}

	@Test
	void getCharactersTest()
	{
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

	@Test
	void getBuildingsTest()
	{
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

	@Test
	void countCharacterTestWithNoType()
	{
		tribe.addCard(new ShamanCard(1, "c1", 2, 3));
		tribe.addCard(new HunterCard(1, "c2", 2, true));
		tribe.addCard(new BuildingCard(1, "b1", 2, 3, new onEndRoundEffect(new OfferCard(' ', 5, 0, 10, 0))));
		tribe.addCard(new InventorCard(1, "c3", 2, InventorCard.InventorIconType.NECKLACE));
		tribe.addCard(new GathererCard(1, "c4", 2));
		tribe.addCard(new BuildingCard(1, "b2", 1, 2, new AddPPType(1, new InventorCollector())));
		tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));

		assertEquals(0, tribe.countCharacterType(new ArtistCollector()));
	}

	@Test
	void countCharacterWithOnlyBuildingsTest()
	{
		tribe.addCard(new BuildingCard(1, "b1", 2, 3, new onEndRoundEffect(new OfferCard(' ', 5, 0, 10, 0))));
		tribe.addCard(new BuildingCard(1, "b2", 1, 2, new AddPPType(1, new InventorCollector())));

		assertEquals(0, tribe.countCharacterType(new BuilderCollector()));
	}

	@Test
	void getEmptyCharacterTypeListTest()
	{
		tribe.addCard(new ShamanCard(1, "c1", 2, 3));
		tribe.addCard(new BuildingCard(1, "b1", 2, 3, new onEndRoundEffect(new OfferCard(' ', 5, 0, 10, 0))));
		tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));

		assertEquals(0, tribe.getCharacterType(new InventorCollector()).size());
	}

	@Test
	void getCharacterTypeListTest()
	{
		tribe.addCard(new ShamanCard(1, "c1", 2, 3));
		tribe.addCard(new ShamanCard(1, "c2", 2, 2));
		tribe.addCard(new BuildingCard(1, "b1", 2, 3, new onEndRoundEffect(new OfferCard(' ', 5, 0, 10, 0))));
		tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));

		assertEquals(2, tribe.getCharacterType(new ShamanCollector()).size());
	}

	@Test
	void getBuilderDiscount()
	{
		tribe.addCard(new ShamanCard(1, "c1", 2, 3));
		tribe.addCard(new BuilderCard(1, "c2", 2, 2, 1));
		tribe.addCard(new InventorCard(1, "c3", 2, InventorCard.InventorIconType.NECKLACE));
		tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));

		assertEquals(3, tribe.getBuilderDiscount());
	}

	@Test
	void getTotalShamanIconTest()
	{
		tribe.addCard(new ShamanCard(1, "c1", 2, 3));
		tribe.addCard(new ShamanCard(1, "c2", 2, 1));
		tribe.addCard(new BuildingCard(1, "b2", 1, 2, new AddPPType(1, new InventorCollector())));
		tribe.addCard(new BuilderCard(1, "c4", 2, 1, 0));

		assertEquals(4, tribe.getTotalShamanIcons());
	}

	@Test
	void calculateScoreTest()
	{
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
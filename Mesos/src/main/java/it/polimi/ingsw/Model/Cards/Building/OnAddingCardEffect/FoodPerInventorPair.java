package it.polimi.ingsw.Model.Cards.Building.OnAddingCardEffect;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Character.InventorCard;
import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.InventorCollector;
import it.polimi.ingsw.Model.Player;

import java.util.HashMap;
import java.util.Map;

public class FoodPerInventorPair implements BuildingEffect
{
	private final Map<InventorCard.InventorIconType, Integer> iconsPair= new HashMap<>();

	@Override
	public void onCharacterAdded(Player player, CharacterCard card)
	{
		InventorCollector check=new InventorCollector();
		card.accept(check);
		if(check.getCollected().isEmpty()) return;

		InventorCard.InventorIconType icon=card.getInventionIcon();

		int pairNow=player.countCharacter(new InventorCollector())/2;
		int pairBefore=iconsPair.getOrDefault(icon, 0);

		if(pairNow>pairBefore)
		{
			player.addFood(3*(pairNow-pairBefore));
			iconsPair.put(icon, pairNow);
		}
	}

	@Override
	public void onAcquire(Player player)
	{
		for(InventorCard.InventorIconType type:InventorCard.InventorIconType.values())
		{
			int pairs=player.countCharacter(new InventorCollector());
			iconsPair.put(type, pairs/2);
		}
	}

	@Override
	public String toString()
	{
		return "Every time you obtain a pair of identical Inventors (same Invention icon), you take 3 food. Not applied on the pairs you already own.";
	}
}
package it.polimi.ingsw.Model.Cards.Building.onAddingCardEffect;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Character.InventorCard;
import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Enums.CharacterType;
import it.polimi.ingsw.Enums.InventorIconType;
import it.polimi.ingsw.Model.Player;

import java.util.HashMap;
import java.util.Map;

public class FoodPerInventorPair implements BuildingEffect
{
	private final Map<InventorIconType, Integer> iconsPair= new HashMap<>();

	@Override
	public void onCharacterAdded(Player player, CharacterCard card)
	{
		if(card.getType()!=CharacterType.INVENTOR) return;

		InventorIconType icon=((InventorCard)card).getInventionIcon();

		int pairNow=(int)player.getTribe()
							   .getCharacterType(CharacterType.INVENTOR)
							   .stream()
							   .filter(c -> c.getType()==CharacterType.INVENTOR)
							   .count()/2;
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
		for(InventorIconType type:InventorIconType.values())
		{
			int pairs=(int)player.getTribe()
								 .getCharacterType(CharacterType.INVENTOR)
								 .stream()
								 .filter(c -> c.getType()==CharacterType.INVENTOR)
								 .count();
			iconsPair.put(type, pairs/2);
		}
	}

	@Override
	public String toString()
	{
		return "Every time you obtain a pair of identical Inventors (same Invention icon), you take 3 food. Not applied on the pairs you already own";
	}
}
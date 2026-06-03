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

		int pairNow=countPairsForIcons(player, icon);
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
			iconsPair.put(type, countPairsForIcons(player, type));
	}

	private int countPairsForIcons(Player player, InventorCard.InventorIconType icon)
	{
		InventorCollector collector=new InventorCollector();
		player.getTribe().getCharacters().forEach(c -> c.accept(collector));

		return (int)collector.getCollected().stream().filter(c -> c.getInventionIcon()==icon).count()/2;
	}

	@Override
	public String toString()
	{
		return "Starting from when you have this Building, every time you obtain a pair of identical Inventors (with the same Invention icon), you take 3 Food tokens. You do not take Food for pairs already owned at the time of acquiring the Building.";
	}
}
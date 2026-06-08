package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Player;

import java.util.ArrayList;
import java.util.List;

public class BuildingCard extends TribeCard
{
	private final int cost;
	private final int prestigePoint;
	private final BuildingEffect effect;

	public BuildingCard(int era, String name, int cost, int prestigePoint, BuildingEffect effect)
	{
		super(era, name);
		this.cost=cost;
		this.prestigePoint=prestigePoint;
		this.effect=effect;
	}

	public int getCost() {return cost;}
	public int getPrestigePoint() {return prestigePoint;}
	public BuildingEffect getEffect() {return effect;}

	@Override
	public void onAcquire(Player player)
	{
		effect.onAcquire(player);
	}

	@Override
	public boolean isBuilding() {
		return true;
	}

	@Override
	public List<BuildingCard> asBuilding()
	{
		return List.of(this);
	}

	@Override
	public String toString()
	{
		return "BUILDING, cost: "+cost+" foods, prestige point: "+prestigePoint+", effect: "+effect.toString();
	}

	@Override
	public List<String> getTexturePaths() {
		List<String> paths = new ArrayList<>(List.of(
			String.format("proprietary/cards_fronts/building_%d.png", getEra())
		));

		paths.addAll(effect.getTexturePaths());

		paths.addAll(List.of(
			String.format("proprietary/cards_details/building_food_%d.png", cost),
			String.format("proprietary/cards_details/building_pp_%d.png", prestigePoint)
		));
		
		return paths;
	}

	@Override
	public String getName() {
		return "Building Card";
	}

	@Override
	public String getDescription() {
		return effect.toString();
	}
}
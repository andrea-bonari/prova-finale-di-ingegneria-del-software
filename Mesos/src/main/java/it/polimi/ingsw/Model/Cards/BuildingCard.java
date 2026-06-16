package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Concrete model implementation representing a playable Building Card<p>
 * Building cards require food token to acquire.
 */
public class BuildingCard extends TribeCard
{
	private final int cost;
	private final int prestigePoint;
	private final BuildingEffect effect;

	/**
	 * Constructs a new instance of a building card, configured with its specific rules parameters.
	 * @param era the game era classification
	 * @param id the unique identifier string for the card
	 * @param cost the resource cost in food tokens
	 * @param prestigePoint the base endgame prestige points granted
	 * @param effect the functional strategy payload
	 */
	public BuildingCard(int era, String id, int cost, int prestigePoint, BuildingEffect effect)
	{
		super(era, id);
		this.cost=cost;
		this.prestigePoint=prestigePoint;
		this.effect=effect;
	}

	@Override
	public int getCost() {return cost;}

	@Override
	public int getPrestigePoint() {return prestigePoint;}

	/**
	 * Exposes the strategy pattern behavior assigned to this card.
	 * @return the operational {@link BuildingEffect} strategy component instance
	 */
	public BuildingEffect getEffect() {return effect;}

	/**
	 * Callback handler executing operational setups upon purchase, immediately 
	 * delegating behavior logic to the localized effect engine.
	 * @param player the active {@link Player} receiving this card instance into their tribe pool
	 */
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
package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.Model.Player;

import java.util.List;

/**
 * A card that a player can draw.
 */
public abstract class TribeCard extends Card
{
	public TribeCard(int era, String id)
	{
		super(era, id);
	}

	public List<CharacterCard> asCharacter() {return List.of();}
	public List<BuildingCard> asBuilding() {return List.of();}
	public int getPrestigePoint() {return 0;}
	public int getBuilderDiscount() {return 0;}
	public int getRitualIcons() {return 0;}
	public void onAcquire(Player player) {}
	public int getCost() {return 0;}
}
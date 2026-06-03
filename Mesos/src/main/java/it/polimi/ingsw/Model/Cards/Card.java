package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.View.GUI.Utils.TexturedAsset;

/**
 * Generic card of the game.
 */
public abstract class Card implements TexturedAsset
{
	private final int era;
	private final String id;

	public Card(int era, String id)
	{
		this.era=era;
		this.id=id;
	}

	public int getEra() {return this.era;}
	public String getId() {return this.id;}

	public boolean isBuilding() {return false;}
	public boolean isEvent() {return false;}
}
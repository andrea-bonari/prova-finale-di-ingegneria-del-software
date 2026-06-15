package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.View.GUI.Utils.TexturedAsset;

import java.util.List;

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

    @Override
    public List<String> getTexturePaths() {
        return null;
    }

    @Override
    public String getName() {
        return null;
    }

    @Override
    public String getDescription() {
        return null;
    }

	public int getEra() {return this.era;}
	public String getId() {return this.id;}

	public boolean isBuilding() {return false;}
	public boolean isEvent() {return false;}
}
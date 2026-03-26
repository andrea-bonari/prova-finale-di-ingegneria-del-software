package it.polimi.ingsw.Model.Cards;

/**
 * Generic card of the game.
 */
public abstract class Card
{
	private final int era;
	private final String name;

	public Card(int era, String name)
	{
		this.era=era;
		this.name=name;
	}

	public int getEra() {return this.era;}
	public String getName() {return this.name;}
}

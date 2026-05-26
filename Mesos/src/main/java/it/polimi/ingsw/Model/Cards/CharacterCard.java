package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.Model.Cards.Character.InventorCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;

import java.util.List;

/**
 * Class defining the character card
 */
public abstract class CharacterCard extends TribeCard
{
	private final int playersNumber;

	/**
	 * Class constructor
	 * @param era Era to which the card belongs
	 * @param id ID of the card
	 * @param playersNumber the minimum number of players this card can be played with
	 */
	public CharacterCard(int era, String id, int playersNumber)
	{
		super(era, id);
		this.playersNumber=playersNumber;
	}

	public int getPlayersNumber() {return playersNumber;}

	@Override
	public List<CharacterCard> asCharacter() {return List.of(this);}

	//methods for derived classes
	public int getShamanIcons() {return 0;}
	public InventorCard.InventorIconType getInventionIcon() {return null;}

    public abstract void accept(CharacterCardVisitor visitor);
}
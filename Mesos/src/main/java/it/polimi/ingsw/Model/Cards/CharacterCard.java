package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.Enums.CharacterType;
import it.polimi.ingsw.Enums.InventorIconType;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;

import java.util.List;

/**
 * Class defining the character card
 */
public abstract class CharacterCard extends TribeCard
{
	private final CharacterType type;
	private final int playersNumber;

	/**
	 * Class constructor
	 * @param era Era to which the card belongs
	 * @param id ID of the card
	 * @param type character type
	 * @param playersNumber the minimum number of players this card can be played with
	 */
	public CharacterCard(int era, String id, CharacterType type, int playersNumber)
	{
		super(era, id);
		this.type=type;
		this.playersNumber=playersNumber;
	}

	public CharacterType getType() {return type;}
	public int getPlayersNumber() {return playersNumber;}

	@Override
	public List<CharacterCard> asCharacter() {return List.of(this);}

	//methods for derived classes
	public int getShamanIcons() {return 0;}
	public InventorIconType getInventionIcon() {return null;}

    public abstract void accept(CharacterCardVisitor visitor);
}
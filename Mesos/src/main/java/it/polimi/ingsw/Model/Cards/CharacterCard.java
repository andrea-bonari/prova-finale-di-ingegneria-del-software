package it.polimi.ingsw.Model.Cards;

import it.polimi.ingsw.Model.Enums.CharacterType;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

/**
 * Class defining the character card
 */
public abstract class CharacterCard extends TribeCard
{
	private final CharacterType type;
	private final int playersNumber;

	/**
	 * Class constructor
	 * @param era Card's era
	 * @param Name Card's name
	 * @param type character type
	 * @param playersNumber the minimum number of players this card can be played with
	 */
	public CharacterCard(int era, String Name, CharacterType type, int playersNumber)
	{
		super(era, Name);
		this.type=type;
		this.playersNumber=playersNumber;
	}

	public CharacterType getType() {return type;}
	public int getPlayersNumber() {return playersNumber;}

	public abstract void onAddedToTribe(Game game, Player player);

	@Override
	public String toString()
	{
		return type.toString();
	}
}
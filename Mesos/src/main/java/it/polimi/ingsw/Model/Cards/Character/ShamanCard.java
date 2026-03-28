package it.polimi.ingsw.Model.Cards.Character;

import it.polimi.ingsw.Model.Enums.CharacterType;
import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

/**
 * Class defining the shaman character card
 */
public class ShamanCard extends CharacterCard
{
	private final int ritualIcons;

	/**
	 * Class constructor
	 * @param era Card's era
	 * @param name Card's name
	 * @param playersNumber the minimum number of players this card can be played with
	 * @param ritualIcons the number of ritual icons of the shaman card
	 */
	public ShamanCard(int era, String name, int playersNumber, int ritualIcons)
	{
		super(era, name, CharacterType.SHAMAN, playersNumber);
		this.ritualIcons=ritualIcons;
	}

	public int getRitualIcons() {return ritualIcons;}

	@Override
	public void onAddedToTribe(Game game, Player player) {} //no effects when added to the player's deck

	@Override
	public String toString()
	{
		return super.toString()+", ritual icons: "+ritualIcons+".";
	}
}
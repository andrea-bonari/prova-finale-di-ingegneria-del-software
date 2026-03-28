package it.polimi.ingsw.Model.Cards.Character;

import it.polimi.ingsw.Model.Enums.CharacterType;
import it.polimi.ingsw.Model.Enums.InventorIconType;
import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

/**
 * Class defining the inventor character card
 */

public class InventorCard extends CharacterCard
{
	private final InventorIconType inventionIcon;

    /**
     * Class constructor
     * @param era Card's era
     * @param name Card's name
     * @param playersNumber the minimum number of players this card can be played with
     * @param inventionIcon the icon type
     */
    public InventorCard(int era, String name, int playersNumber, InventorIconType inventionIcon)
	{
        super(era, name, CharacterType.INVENTOR, playersNumber);
        this.inventionIcon=inventionIcon;
    }

    public InventorIconType getInventionIcon() {return inventionIcon;}

    @Override
    public void onAddedToTribe(Game game, Player player) {} //no effects when added to the player's deck

	@Override
	public String toString()
	{
		return super.toString()+", invention: "+inventionIcon+".";
	}
}
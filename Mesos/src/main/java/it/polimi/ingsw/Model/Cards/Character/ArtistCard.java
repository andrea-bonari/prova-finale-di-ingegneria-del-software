package it.polimi.ingsw.Model.Cards.Character;

import java.util.List;
import java.util.Random;

import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;
import it.polimi.ingsw.View.GUI.GUICommons;

/**
 * Class defining the artist character card
 */
public class ArtistCard extends CharacterCard
{
	/**
	 * @param era Card's era
	 * @param id Card's id
	 * @param playersNumber the minimum number of players this card can be played with
	 */
	public ArtistCard(int era, String id, int playersNumber)
	{
		super(era, id, playersNumber);
	}

	@Override
	public String toString()
	{
		return "ARTIST.";
	}

    @Override
    public void accept(CharacterCardVisitor visitor) {
        visitor.visit(this);
    }

	@Override
	public List<String> getTexturePaths() {
		int variant = new Random(getId().hashCode()).nextInt(2) + 1;

		return List.of(
			GUICommons.url("proprietary/cards_fronts/artist_%d.png", variant),
			GUICommons.url("proprietary/cards_fronts/card_wrapper_bls_trs.png"),
			GUICommons.url("proprietary/cards_details/artist_icons.png")
		);
	}

	@Override
	public String getName() {
		return "Artist";
	}

	@Override
	public String getDescription() {
		return """
During the Cave Paintings Event, you can gain or lose Prestige Points based on the number of Artists in your tribe. (see __Event tutorial__)
				
At the end of the game, you gain 10 Prestige Points for every two Artists in your tribe.""";
	}
}
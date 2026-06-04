package it.polimi.ingsw.Model.Cards.Event;

import it.polimi.ingsw.Model.Cards.EventCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.ArtistCollector;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

/**
 * Class defining the Cave Painting Event Card
 */
public class CavePaintingEventCard extends EventCard {

    private final int minArtists;
    private final int prestigePerArtist;
    private final int penalty;

    /**
     * Class constructor
     * @param era Era to which the card belongs
	 * @param id ID of the card
	 * @param isFinal ID {@code True}, the card is a final event
     * @param minArtists Minimum number of artists required
     * @param prestigePerArtist Prestige points obtained for each artist
     * @param penalty Penalty to be inflicted
     */
    public CavePaintingEventCard(int era, String id, boolean isFinal, int minArtists, int prestigePerArtist, int penalty) {
        super(era, id, isFinal);
        this.minArtists = minArtists;
        this.prestigePerArtist = prestigePerArtist;
        this.penalty = penalty;
    }

    public int getMinArtists() { return minArtists; }
    public int getPrestigePerArtist() { return prestigePerArtist; }
    public int getPenalty() { return penalty; }

    /**
     * Method to resolve the event
     * @param game Reference to the given game
     */
    @Override
    public void resolve(Game game) {
        for(Player p : game.getPlayers())
        {
            if (!p.connected)
                continue;

            int artists = p.countCharacter(new ArtistCollector());

            if(artists >= minArtists)
                p.addPrestige(artists * prestigePerArtist);
            else
                p.losePrestige(penalty);

			p.getBuildings().forEach(b -> b.getEffect().onEvent(this, p));
        }
    }

	@Override
	public String toString()
	{
		return "EVENT, cave painting: gain "+prestigePerArtist+" Prestige Points if you have >="+minArtists+" artists. Lose "+penalty+" if you have fewer artists.";
	}
}

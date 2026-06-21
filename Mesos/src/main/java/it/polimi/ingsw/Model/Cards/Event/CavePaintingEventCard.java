package it.polimi.ingsw.Model.Cards.Event;

import it.polimi.ingsw.Model.Cards.EventCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.ArtistCollector;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

import java.util.List;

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

    @Override
    public List<String> getTexturePaths() {
        return List.of(
				"proprietary/cards_fronts/cave_painting.png",
				String.format("proprietary/cards_details/cave_painting_icons_%d_%d.png", penalty, prestigePerArtist)
        );
    }

    @Override
    public String getName() {
        return "Cave Painting";
    }

    @Override
    public String getDescription() {
        return """
				To gain Prestige Points with this Event, you must have a minimum number of Artists, as indicated by the Event card.
				
				If you have the number of Artists indicated by the Event Card in the top line, you lose the amount of Prestige Points indicated.
				
				If, on the other hand, you have the number of Artists indicated in the lower line, you gain the indicated amount of Prestige Points for each of your Artists.
				
				In this case, you would gain %d Prestige Points if you have %d or more Artists, otherwise you would lose %d Prestige Points.
				""".formatted(prestigePerArtist, minArtists, penalty);
    }
}

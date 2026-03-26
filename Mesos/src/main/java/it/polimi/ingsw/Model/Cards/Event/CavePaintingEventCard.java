package it.polimi.ingsw.Model.Cards.Event;

import it.polimi.ingsw.Model.Cards.EventCard;
import it.polimi.ingsw.Model.Enums.EventType;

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
     * @param minArtists Minimum number of artists required
     * @param prestigePerArtist Prestige points obtained for each artist
     * @param penalty Penalty to be inflicted
     */
    public CavePaintingEventCard(int era, int minArtists, int prestigePerArtist, int penalty) {
        super(era, EventType.CAVE_PAINTING, "Cave Painting");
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
        for(Player player : game.getPlayers())
        {
            int artists = player.getTribe().countCharacterType(CharacterType.ARTIST);

            if(artists >= minArtists)
                player.addPrestige(artists * prestigePerArtist);
            else
                player.losePrestige(penalty);

            for(BuildingCard b : player.getBuildings())
                b.getEffect().onEvent(game, player, this.getType());
        }
    }
    }


}

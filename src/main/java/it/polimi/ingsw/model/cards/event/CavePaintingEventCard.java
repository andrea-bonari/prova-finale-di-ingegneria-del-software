package it.polimi.ingsw.model.cards.event;

import it.polimi.ingsw.model.cards.EventCard;
import it.polimi.ingsw.model.cards.visitors.character.ArtistCollector;
import it.polimi.ingsw.model.Game;
import it.polimi.ingsw.model.Player;

import it.polimi.ingsw.utils.AssetResolver;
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
     *
     * @param era               Era to which the card belongs
     * @param id                ID of the card
     * @param isFinal           ID {@code True}, the card is a final event
     * @param minArtists        Minimum number of artists required
     * @param prestigePerArtist Prestige points obtained for each artist
     * @param penalty           Penalty to be inflicted
     */
    public CavePaintingEventCard(int era, String id, boolean isFinal, int minArtists, int prestigePerArtist, int penalty) {
        super(era, id, isFinal);
        this.minArtists = minArtists;
        this.prestigePerArtist = prestigePerArtist;
        this.penalty = penalty;
    }

    /**
     * @return the minimum number of artists required
     */
    public int getMinArtists() {
        return minArtists;
    }

    /**
     * @return the prestige points obtained for each artist
     */
    public int getPrestigePerArtist() {
        return prestigePerArtist;
    }

    /**
     * @return the penalty to be inflicted
     */
    public int getPenalty() {
        return penalty;
    }

    /**
     * Method to resolve the event
     *
     * @param game Reference to the given game
     */
    @Override
    public void resolve(Game game) {
        for (Player p : game.getPlayers()) {
            if (!p.connected)
                continue;

            int artists = p.countCharacter(new ArtistCollector());

            if (artists >= minArtists)
                p.addPrestige(artists * prestigePerArtist);
            else
                p.losePrestige(penalty);

            p.getBuildings().forEach(b -> b.getEffect().onEvent(this, p));
        }
    }

    /**
     * @return a string representation of the card, including its type and the associated prestige points and penalties.
     */
    @Override
    public String toString() {
        return "EVENT, cave painting: gain " + prestigePerArtist + " Prestige Points if you have >=" + minArtists + " artists. Lose " + penalty + " if you have fewer artists.";
    }

    /**
     * Provides the texture paths for the cave painting event card, typically used for rendering the card's visual representation in the game interface.
     *
     * @return a list of strings representing the file paths to the textures associated with this event
     */
    @Override
    public List<String> getTexturePaths() {
        List<String> fromCatalog = AssetResolver.getTextures("card.cave_painting");
        if (!fromCatalog.isEmpty()) {
            final String pen = String.valueOf(penalty);
            final String pr = String.valueOf(prestigePerArtist);
            return fromCatalog.stream().map(s -> s.replace("{penalty}", pen).replace("{prestige}", pr)).toList();
        }

        return List.of(
                "proprietary/cards_fronts/cave_painting.png",
                String.format("proprietary/cards_details/cave_painting_icons_%d_%d.png", penalty, prestigePerArtist)
        );
    }

    /**
     * @return the name of the event card, which is "Cave Painting" in this case.
     */
    @Override
    public String getName() {
        String n = AssetResolver.getName("card.cave_painting");
        return n == null ? "Cave Painting" : n;
    }

    /**
     * Provides a detailed description of the cave painting event card's effects and interactions within the game, particularly regarding its role in awarding or penalizing prestige points based on the number of artists a player has.
     *
     * @return a string containing the description of the cave painting event card's effects
     */
    @Override
    public String getDescription() {
        String d = AssetResolver.getDescription("card.cave_painting");
        return d == null ? """
            To gain Prestige Points with this Event, you must have a minimum number of Artists, as indicated by the Event card.
                
            If you have the number of Artists indicated by the Event Card in the top line, you lose the amount of Prestige Points indicated.
                
            If, on the other hand, you have the number of Artists indicated in the lower line, you gain the indicated amount of Prestige Points for each of your Artists.
                
            In this case, you would gain %d Prestige Points if you have %d or more Artists, otherwise you would lose %d Prestige Points.
            """.formatted(prestigePerArtist, minArtists, penalty) : d.formatted(prestigePerArtist, minArtists, penalty);
    }
}

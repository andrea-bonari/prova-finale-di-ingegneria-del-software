package it.polimi.ingsw.model.cards.character;

import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor;

import it.polimi.ingsw.utils.AssetResolver;
import java.util.List;
import java.util.Random;

/**
 * Class defining the artist character card
 */
public class ArtistCard extends CharacterCard {
    /**
     * @param era           Card's era
     * @param id            Card's id
     * @param playersNumber the minimum number of players this card can be played with
     */
    public ArtistCard(int era, String id, int playersNumber) {
        super(era, id, playersNumber);
    }

    /**
     * @return a string representation of the card.
     */
    @Override
    public String toString() {
        return "ARTIST.";
    }

    /**
     * Accepts a visitor that can perform operations on this card, following the Visitor design pattern.
     *
     * @param visitor the visitor that will visit this card
     */
    @Override
    public void accept(CharacterCardVisitor visitor) {
        visitor.visit(this);
    }

    /**
     * Provides the texture paths for the artist card, typically used for rendering the card's visual representation in the game interface.
     *
     * @return a list of strings representing the file paths to the textures associated with this artist
     */
    @Override
    public List<String> getTexturePaths() {
        int variant = new Random(getId().hashCode()).nextInt(2) + 1;
        List<String> fromCatalog = AssetResolver.getTextures("card.artist");
        if (!fromCatalog.isEmpty()) {
            final String v = String.valueOf(variant);
            return fromCatalog.stream().map(s -> s.replace("{variant}", v)).toList();
        }

        return List.of(
                String.format("proprietary/cards_fronts/artist_%d.png", variant),
                "proprietary/cards_fronts/card_wrapper_bls_trs.png",
                "proprietary/cards_details/artist_icons.png");
    }

    /**
     * Returns the name of the character card, which is "Artist" in this case.
     *
     * @return the name of the character card
     */
    @Override
    public String getName() {
        String n = AssetResolver.getName("card.artist");
        return n == null ? "Artist" : n;
    }

    /**
     * Provides a detailed description of the artist card's effects and interactions within the game, particularly during the Cave Paintings Event and at the end of the game.
     *
     * @return a string containing the description of the artist card's effects
     */
    @Override
    public String getDescription() {
        String d = AssetResolver.getDescription("card.artist");
        return d == null ? """
            During the Cave Paintings Event, you can gain or lose Prestige Points based on the number of Artists in your tribe. (see __Event tutorial__)
                
            At the end of the game, you gain 10 Prestige Points for every two Artists in your tribe.
            """ : d;
    }
}
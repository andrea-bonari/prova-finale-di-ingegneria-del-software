package it.polimi.ingsw.model.cards.character;

import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor;

import it.polimi.ingsw.utils.AssetResolver;
import java.util.List;
import java.util.Random;

/**
 * Class defining the Gathered character card
 */
public class GathererCard extends CharacterCard {
    /**
     * Class constructor
     *
     * @param era           Card's era
     * @param id            Card's id
     * @param playersNumber the minimum number of players this card can be played with
     */
    public GathererCard(int era, String id, int playersNumber) {
        super(era, id, playersNumber);
    }

    /**
     * @return a string representation of the card.
     */
    @Override
    public String toString() {
        return "GATHERER.";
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
     * Provides the texture paths for the gatherer card, typically used for rendering the card's visual representation in the game interface.
     *
     * @return a list of strings representing the file paths to the textures associated with this gather
     */
    @Override
    public List<String> getTexturePaths() {
        int variant = new Random(getId().hashCode()).nextInt(2) + 1;
        List<String> fromCatalog = AssetResolver.getTextures("card.gatherer");
        if (!fromCatalog.isEmpty()) {
            final String v = String.valueOf(variant);
            return fromCatalog.stream().map(s -> s.replace("{variant}", v)).toList();
        }

        return List.of(
                String.format("proprietary/cards_fronts/gatherer_%d.png", variant),
                "proprietary/cards_fronts/card_wrapper_bll_trs.png",
                "proprietary/cards_details/gatherer_icons.png"
        );
    }

    /**
     * Returns the name of the character card, which is "Gatherer" in this case.
     *
     * @return the name of the character card
     */
    @Override
    public String getName() {
        String n = AssetResolver.getName("card.gatherer");
        return n == null ? "Gatherer" : n;
    }

    /**
     * Provides a detailed description of the gatherer card's effects and interactions within the game, particularly regarding its discount on food costs during the Sustenance Event.
     *
     * @return a string containing the description of the gatherer card's effects
     */
    @Override
    public String getDescription() {
        String fromCatalog = AssetResolver.getDescription("card.gatherer");
        if (fromCatalog != null && !fromCatalog.isBlank()) return fromCatalog;

        return """
            During the Sustenance Event (see __Event tutorial__), they provide a discount of 3 Food tokens on the total you would have to pay.
                
            **Note: You do not take any Food from the Gatherers under any circumstances.**
            """;
    }

}
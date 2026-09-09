package it.polimi.ingsw.model.cards.character;

import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor;

import it.polimi.ingsw.utils.AssetResolver;
import java.util.List;
import java.util.Random;

/**
 * Class defining the builder character card
 */
public class BuilderCard extends CharacterCard {
    private final int discount;
    private final int prestigePoint;

    /**
     * Class constructor
     *
     * @param era           Card's era
     * @param id            Card's id
     * @param playersNumber the minimum number of players this card can be played with
     * @param discount      the card's discount when a player picks a building
     * @param prestigePoint point of the card
     */
    public BuilderCard(int era, String id, int playersNumber, int discount, int prestigePoint) {
        super(era, id, playersNumber);
        this.discount = discount;
        this.prestigePoint = prestigePoint;
    }

    /**
     * Gets the discount value provided by this Builder card when acquiring Building cards.
     *
     * @return the discount value for Building cards
     */
    @Override
    public int getBuilderDiscount() {
        return discount;
    }

    /**
     * Gets the prestige points awarded by this Builder card at the end of the game.
     *
     * @return the prestige points value for this Builder card
     */
    @Override
    public int getPrestigePoint() {
        return prestigePoint;
    }

    /**
     * Provides a string representation of the card, including its type, discount, and prestige points.
     *
     * @return a string describing the Builder card
     */
    @Override
    public String toString() {
        return "BUILDER, discount: " + discount + ", PP: " + prestigePoint + ".";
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
     * Provides the texture paths for the builder card, typically used for rendering the card's visual representation in the game interface.
     *
     * @return a list of strings representing the file paths to the textures associated with this builder
     */
    @Override
    public List<String> getTexturePaths() {
        int variant = new Random(getId().hashCode()).nextInt(2) + 1;
        List<String> fromCatalog = AssetResolver.getTextures("card.builder");
        if (!fromCatalog.isEmpty()) {
            final String v = String.valueOf(variant);
            return fromCatalog.stream().map(s -> s.replace("{variant}", v)).toList();
        }

        return List.of(
                String.format("proprietary/cards_fronts/builder_%d.png", variant),
                "proprietary/cards_fronts/card_wrapper_bls_trl.png",
                String.format("proprietary/cards_details/builder_icons_%d_%d.png", discount, prestigePoint)
        );
    }

    /**
     * Returns the name of the character card, which is "Builder" in this case.
     *
     * @return the name of the character card
     */
    @Override
    public String getName() {
        String n = AssetResolver.getName("card.builder");
        return n == null ? "Builder" : n;
    }

    /**
     * Provides a detailed description of the builder card's effects and interactions within the game, particularly regarding its discount on Building cards and prestige points at the end of the game.
     *
     * @return a string containing the description of the builder card's effects
     */
    @Override
    public String getDescription() {
        return """
                During the game, each Builder reduces the Food cost of every Building card you take by the amount indicated in top right corner.
                
                At the end of the game, each Builder provides the Prestige Points indicated in the lower left corner of the card.
                """;
    }
}
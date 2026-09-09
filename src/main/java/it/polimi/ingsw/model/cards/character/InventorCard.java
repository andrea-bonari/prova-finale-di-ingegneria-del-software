package it.polimi.ingsw.model.cards.character;

import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor;

import it.polimi.ingsw.utils.AssetResolver;
import java.util.List;
import java.util.Random;

/**
 * Class defining the inventor character card
 */

public class InventorCard extends CharacterCard {
    private final InventorIconType inventionIcon;

    /**
     * Enumeration representing the different types of invention icons that can be associated with an Inventor card. Each icon type corresponds to a specific invention that can be represented on the card.
     */
    public enum InventorIconType {
        BOAT,
        ARROW,
        HOOK,
        NECKLACE,
        BOWL,
        ROPE,
        DOLL,
        FLUTE,
        LEATHER,
        BREAD
    }

    /**
     * Class constructor
     *
     * @param era           Card's era
     * @param id            Card's id
     * @param playersNumber the minimum number of players this card can be played with
     * @param inventionIcon the icon type
     */
    public InventorCard(int era, String id, int playersNumber, InventorIconType inventionIcon) {
        super(era, id, playersNumber);
        this.inventionIcon = inventionIcon;
    }

    /**
     * @return the icon type of the invention associated with this Inventor card
     */
    public InventorCard.InventorIconType getInventionIcon() {
        return inventionIcon;
    }

    /**
     * @return a string representation of the card, including its type and the associated invention icon.
     */
    @Override
    public String toString() {
        return "INVENTOR, invention: " + inventionIcon + ".";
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
     * Provides the texture paths for the inventor card, typically used for rendering the card's visual representation in the game interface.
     *
     * @return a list of strings representing the file paths to the textures associated with this inventor
     */
    @Override
    public List<String> getTexturePaths() {
        int variant = new Random(getId().hashCode()).nextInt(2) + 1;
        List<String> fromCatalog = AssetResolver.getTextures("card.inventor");
        if (!fromCatalog.isEmpty()) {
            final String v = String.valueOf(variant);
            final String icon = inventionIcon.toString().toLowerCase();
            return fromCatalog.stream().map(s -> s.replace("{variant}", v).replace("{icon}", icon)).toList();
        }

        return List.of(
                String.format("proprietary/cards_fronts/inventor_%d.png", variant),
                "proprietary/cards_fronts/card_wrapper_trl.png",
                String.format("proprietary/cards_details/inventor_icons_%s.png", inventionIcon.toString().toLowerCase())
        );
    }

    /**
     * Returns the name of the character card, which is "Inventor" in this case.
     *
     * @return the name of the character card
     */
    @Override
    public String getName() {
        String n = AssetResolver.getName("card.inventor");
        return n == null ? "Inventor" : n;
    }

    /**
     * Provides a detailed description of the inventor card's effects and interactions within the game, particularly regarding its role in providing prestige points based on the number of different invention icons collected by the player.
     *
     * @return a string containing the description of the inventor card's effects
     */
    @Override
    public String getDescription() {
        String d = AssetResolver.getDescription("card.inventor");
        return d == null ? """
            At the end of the game, Inventors provide a number of Prestige Points equal to the number of Inventors in your tribe multiplied by the number of different Invention icons you have.
                
            There are 10 different Invention icons.
            """ : d;
    }
}
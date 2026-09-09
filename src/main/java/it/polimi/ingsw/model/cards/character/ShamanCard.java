package it.polimi.ingsw.model.cards.character;

import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor;

import it.polimi.ingsw.utils.AssetResolver;
import java.util.List;
import java.util.Random;

/**
 * Class defining the shaman character card
 */
public class ShamanCard extends CharacterCard {
    private final int ritualIcons;

    /**
     * Class constructor
     *
     * @param era           Card's era
     * @param id            Card's id
     * @param playersNumber the minimum number of players this card can be played with
     * @param ritualIcons   the number of ritual icons of the shaman card
     */
    public ShamanCard(int era, String id, int playersNumber, int ritualIcons) {
        super(era, id, playersNumber);
        this.ritualIcons = ritualIcons;
    }

    /**
     * @return the number of ritual icons of the shaman card
     */
    public int getRitualIcons() {
        return ritualIcons;
    }

    /**
     * @return a string representation of the card, including its type and the number of ritual icons.
     */
    @Override
    public String toString() {
        return "SHAMAN, ritual icons: " + ritualIcons + ".";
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
     * Provides the texture paths for the shaman card, typically used for rendering the card's visual representation in the game interface.
     *
     * @return a list of strings representing the file paths to the textures associated with this shaman
     */
    @Override
    public List<String> getTexturePaths() {
        int variant = new Random(getId().hashCode()).nextInt(2) + 1;
        List<String> fromCatalog = AssetResolver.getTextures("card.shaman");
        if (!fromCatalog.isEmpty()) {
            final String v = String.valueOf(variant);
            final String r = String.valueOf(ritualIcons);
            return fromCatalog.stream().map(s -> s.replace("{variant}", v).replace("{ritual}", r)).toList();
        }

        return List.of(
                String.format("proprietary/cards_fronts/shaman_%d.png", variant),
                "proprietary/cards_fronts/card_wrapper_bls_trl.png",
                String.format("proprietary/cards_details/shaman_icons_%d.png", ritualIcons)
        );
    }

    /**
     * Returns the name of the character card, which is "Shaman" in this case.
     *
     * @return the name of the character card
     */
    @Override
    public String getName() {
        String n = AssetResolver.getName("card.shaman");
        return n == null ? "Shaman" : n;
    }

    /**
     * Provides a detailed description of the shaman card's effects and interactions within the game, particularly regarding its role in the Shamanic Ritual Event and how the number of ritual icons affects prestige points.
     *
     * @return a string containing the description of the shaman card's effects
     */
    @Override
    public String getDescription() {
        String d = AssetResolver.getDescription("card.shaman");
        return d == null ? """
            Shamans can show from 1 to 3 star icons.
                
            During the Shamanic Ritual Event, having the majority of these icons provides Prestige Points; having the minority, on the other hand, results in losing Prestige Points (see __Event tutorial__ for more details).
            """ : d;
    }
}
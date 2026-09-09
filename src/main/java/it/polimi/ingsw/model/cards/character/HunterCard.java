package it.polimi.ingsw.model.cards.character;

import it.polimi.ingsw.model.cards.CharacterCard;
import it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor;
import it.polimi.ingsw.model.cards.visitors.character.HunterCollector;
import it.polimi.ingsw.model.Player;

import it.polimi.ingsw.utils.AssetResolver;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

/**
 * Class defining the Hunter character card
 */
public class HunterCard extends CharacterCard {
    private final boolean hasImmediateFoodBonus;

    /**
     * Class constructor
     *
     * @param era                   Card's era
     * @param id                    Card's id
     * @param playersNumber         the minimum number of players this card can be played with
     * @param hasImmediateFoodBonus {@code true} if the card has food bonus
     */
    public HunterCard(int era, String id, int playersNumber, boolean hasImmediateFoodBonus) {
        super(era, id, playersNumber);
        this.hasImmediateFoodBonus = hasImmediateFoodBonus;
    }

    /**
     * Callback triggered immediately when the player acquires the card, to apply instant food bonus.
     *
     * @param player the {@link Player} whose acquired the card
     */
    @Override
    public void onAcquire(Player player) {
        if (hasImmediateFoodBonus) {
            int food = player.countCharacter(new HunterCollector());
            player.addFood(food);
        }
    }

    /**
     * @return a string representation of the card, indicating whether it has an immediate food bonus.
     */
    @Override
    public String toString() {
        return "HUNTER" + (hasImmediateFoodBonus ? ", has immediate food." : ".");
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
     * Provides the texture paths for the hunter card, typically used for rendering the card's visual representation in the game interface.
     *
     * @return a list of strings representing the file paths to the textures associated with this hunter
     */
    @Override
    public List<String> getTexturePaths() {
        int variant = new Random(getId().hashCode()).nextInt(2) + 1;
        List<String> fromCatalog = AssetResolver.getTextures("card.hunter");
        if (!fromCatalog.isEmpty()) {
            final String v = String.valueOf(variant);
            List<String> base = fromCatalog.stream().map(s -> s.replace("{variant}", v)).toList();
            // add wrappers and icon overlays depending on marked state
            if (hasImmediateFoodBonus) {
                return Stream.concat(base.stream(), Stream.of("proprietary/cards_fronts/card_wrapper_bls_trl.png", "proprietary/cards_details/hunter_icons_marked.png")).toList();
            } else {
                return Stream.concat(base.stream(), Stream.of("proprietary/cards_fronts/card_wrapper_bls_trs.png", "proprietary/cards_details/hunter_icons.png")).toList();
            }
        }

        if (hasImmediateFoodBonus) {
            return List.of(
                    String.format("proprietary/cards_fronts/hunter_%d.png", variant),
                    "proprietary/cards_fronts/card_wrapper_bls_trl.png",
                    "proprietary/cards_details/hunter_icons_marked.png"
            );
        } else {
            return List.of(
                    String.format("proprietary/cards_fronts/hunter_%d.png", variant),
                    "proprietary/cards_fronts/card_wrapper_bls_trs.png",
                    "proprietary/cards_details/hunter_icons.png"
            );
        }
    }

    /**
     * Returns the name of the character card, which is "Hunter" in this case.
     *
     * @return the name of the character card
     */
    @Override
    public String getName() {
        String n = AssetResolver.getName("card.hunter");
        return n == null ? "Hunter" : n;
    }

    /**
     * Provides a detailed description of the hunter card's effects and interactions within the game, particularly regarding its immediate food bonus and its role during the Hunt Event.
     */
    @Override
    public String getDescription() {
        String d = AssetResolver.getDescription("card.hunter");
        return d == null ? """
            Whenever you add a Hunter without a Food icon to your tribe, you get nothing. Whenever you add a Hunter with a food icon to your tribe, immediately take 1 Food token for each Huner in your tribe (with or without a Food icon).
                
            During the Hunt Event, you take Food and gain Prestige Points based on the number of Hunters in your tribe (see __Event tutorial__).
            """ : d;
    }
}
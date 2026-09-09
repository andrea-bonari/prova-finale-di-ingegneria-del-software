package it.polimi.ingsw.model.cards.event;

import it.polimi.ingsw.model.cards.EventCard;
import it.polimi.ingsw.model.cards.visitors.character.GathererCollector;
import it.polimi.ingsw.model.Game;
import it.polimi.ingsw.model.Player;

import it.polimi.ingsw.utils.AssetResolver;
import java.util.List;

/**
 * Class defining the Sustenance Event Card
 */
public class SustenanceEventCard extends EventCard {

    private final int penaltyPerUnfed;

    /**
     * Class constructor
     *
     * @param era             Era to which the card belongs
     * @param id              ID of the card
     * @param isFinal         ID {@code True}, the card is a final event
     * @param penaltyPerUnfed Penalty inflicted from the event
     */
    public SustenanceEventCard(int era, String id, boolean isFinal, int penaltyPerUnfed) {
        super(era, id, isFinal);
        this.penaltyPerUnfed = penaltyPerUnfed;
    }

    /**
     * @return the penalty inflicted from the event
     */
    public int getPenaltyPerUnfed() {
        return penaltyPerUnfed;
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

            p.getBuildings().forEach(b -> b.getEffect().onEvent(this, p));

            int characters = p.getTribe().getCharacters().size();
            int discount = p.countCharacter(new GathererCollector()) * 3 + p.getSustenanceDiscount();

            int requiredFood = Math.max(0, characters - discount);
            int paid = p.spendFoodUpTo(requiredFood);
            int unfed = requiredFood - paid;

            if (unfed > 0)
                p.losePrestige(unfed * penaltyPerUnfed);

            //flag reset
            p.setSustenanceDiscount(0);
        }
    }

    /**
     * Overrides event card type checks to signal that this is a sustenance event card.
     *
     * @return {@code true} unconditionally
     */
    @Override
    public boolean isSustenance() {
        return true;
    }

    /**
     * @return a string representation of the card, including its type and the associated penalty for each unfed character.
     */
    @Override
    public String toString() {
        return "EVENT, sustenance: you have to pay food for every character in your tribe. If you don't have enough food, you will pay " + penaltyPerUnfed + " PP for each unfed character.";
    }

    /**
     * @return the name of the event card, which is "Sustenance" in this case.
     */
    @Override
    public List<String> getTexturePaths() {
        List<String> fromCatalog = AssetResolver.getTextures("card.sustenance");
        if (!fromCatalog.isEmpty()) {
            final String p = String.valueOf(penaltyPerUnfed);
            return fromCatalog.stream().map(s -> s.replace("{penalty}", p)).toList();
        }

        return List.of(
                "proprietary/cards_fronts/sustenance.png",
                String.format("proprietary/cards_details/sustenance_icons_1_%d.png", penaltyPerUnfed)
        );
    }

    /**
     * @return the name of the event card, which is "Sustenance" in this case.
     */
    @Override
    public String getName() {
        String n = AssetResolver.getName("card.sustenance");
        return n == null ? "Sustenance" : n;
    }

    /**
     * Provides a detailed description of the sustenance event card's effects and interactions within the game, particularly regarding its role in penalizing players for unfed characters based on their available food resources.
     *
     * @return a string containing the description of the sustenance event card's effects
     */
    @Override
    public String getDescription() {
        String d = AssetResolver.getDescription("card.sustenance");
        return d == null ? """
            Pay 1 Food token for each Character card in your tribe (Building cards do not count). If, after paying all the Food you have, you couldn't feed all your Characters, you lose the amount of Prestige Points indicated on the Event card for each Character you couldn't feed.
                
            You cannot choose to lose Prestige Points to avoid paying Food
                
            In any case, keep all your Characters, even if you don't have enough Food to feed them all.
                
            __Remember: each Gatherer gives you a discount of 3 Food.__
                
            If there are multiple Events to resolve, Sustenance must be resolved last.
                
            In this case, you would have to pay 1 Food token for each Character in your tribe. If you don't have enough Food tokens to feed all your Characters, you would lose %d Prestige Points for each unfed Character.
            """.formatted(penaltyPerUnfed) : d.formatted(penaltyPerUnfed);
    }
}

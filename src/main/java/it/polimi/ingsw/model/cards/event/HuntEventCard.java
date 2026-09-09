package it.polimi.ingsw.model.cards.event;

import it.polimi.ingsw.model.cards.EventCard;
import it.polimi.ingsw.model.cards.visitors.character.HunterCollector;
import it.polimi.ingsw.model.Game;
import it.polimi.ingsw.model.Player;

import it.polimi.ingsw.utils.AssetResolver;
import java.util.List;

/**
 * Class defining the Hunt Event Card
 */
public class HuntEventCard extends EventCard {

    private final int prestigePerHunter;

    /**
     * Class constructor
     *
     * @param era               Era to which the card belongs
     * @param id                ID of the card
     * @param isFinal           ID {@code True}, the card is a final event
     * @param prestigePerHunter Prestige points obtained for each hunter
     */
    public HuntEventCard(int era, String id, boolean isFinal, int prestigePerHunter) {
        super(era, id, isFinal);
        this.prestigePerHunter = prestigePerHunter;
    }

    /**
     * @return the prestige points obtained for each hunter
     */
    public int getPrestigePerHunter() {
        return prestigePerHunter;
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

            int hunters = p.countCharacter(new HunterCollector());

            p.addFood(1);
            p.addPrestige(hunters * prestigePerHunter);

            p.getBuildings().forEach(b -> b.getEffect().onEvent(this, p));
        }
    }

    /**
     * @return a string representation of the card, including its type and the associated prestige points for each hunter.
     */
    @Override
    public String toString() {
        return "EVENT, hunt: take 1 Food token and gain the amount of " + prestigePerHunter + " Prestige Points for each Hunter in your tribe.";
    }

    /**
     * Provides the texture paths for the hunt event card, typically used for rendering the card's visual representation in the game interface.
     *
     * @return a list of strings representing the file paths to the textures associated with this event
     */
    @Override
    public List<String> getTexturePaths() {
        List<String> fromCatalog = AssetResolver.getTextures("card.hunt");
        if (!fromCatalog.isEmpty()) {
            final String p = String.valueOf(prestigePerHunter);
            return fromCatalog.stream().map(s -> s.replace("{points}", p)).toList();
        }

        return List.of(
                "proprietary/cards_fronts/hunt.png",
                String.format("proprietary/cards_details/hunt_icons_1_%d.png", prestigePerHunter)
        );
    }

    /**
     * @return the name of the event card, which is "Hunt" in this case.
     */
    @Override
    public String getName() {
        String n = AssetResolver.getName("card.hunt");
        return n == null ? "Hunt" : n;
    }

    /**
     * Provides a detailed description of the hunt event card's effects and interactions within the game, particularly regarding its role in awarding prestige points based on the number of hunters a player has.
     *
     * @return a string containing the description of the hunt event card's effects
     */
    @Override
    public String getDescription() {
        String d = AssetResolver.getDescription("card.hunt");
        return d == null ? """
            Take 1 Food token and gain the amount of Prestige Points indicated on the card for each Hunter in your tribe.
                
            In this case, you would gain %d Prestige Points for each Hunter in your tribe.
            """.formatted(prestigePerHunter) : d.formatted(prestigePerHunter);
    }
}

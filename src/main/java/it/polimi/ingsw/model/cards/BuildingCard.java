package it.polimi.ingsw.model.cards;

import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.model.Player;

import it.polimi.ingsw.utils.AssetResolver;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete model implementation representing a playable Building Card<p>
 * Building cards require food token to acquire.
 */
public class BuildingCard extends TribeCard {
    private final int cost;
    private final int prestigePoint;
    private final BuildingEffect effect;

    /**
     * Constructs a new instance of a building card, configured with its specific rules parameters.
     *
     * @param era           the game era classification
     * @param id            the unique identifier string for the card
     * @param cost          the resource cost in food tokens
     * @param prestigePoint the base endgame prestige points granted
     * @param effect        the functional strategy payload
     */
    public BuildingCard(int era, String id, int cost, int prestigePoint, BuildingEffect effect) {
        super(era, id);
        this.cost = cost;
        this.prestigePoint = prestigePoint;
        this.effect = effect;
    }

    /**
     * @return the resource cost in food tokens required to acquire this card
     */
    @Override
    public int getCost() {
        return cost;
    }

    /**
     * @return the base endgame prestige points granted by this card
     */
    @Override
    public int getPrestigePoint() {
        return prestigePoint;
    }

    /**
     * Exposes the strategy pattern behavior assigned to this card.
     *
     * @return the operational {@link BuildingEffect} strategy component instance
     */
    public BuildingEffect getEffect() {
        return effect;
    }

    /**
     * Callback handler executing operational setups upon purchase, immediately
     * delegating behavior logic to the localized effect engine.
     *
     * @param player the active {@link Player} receiving this card instance into their tribe pool
     */
    @Override
    public void onAcquire(Player player) {
        effect.onAcquire(player);
    }

    /**
     * @return true if this card is a building card, false otherwise
     */
    @Override
    public boolean isBuilding() {
        return true;
    }

    /**
     * @return a list containing this card instance, as it is a building card
     */
    @Override
    public List<BuildingCard> asBuilding() {
        return List.of(this);
    }

    /**
     * @return a string representation of the building card, including its cost, prestige points, and effect description
     */
    @Override
    public String toString() {
        return "BUILDING, cost: " + cost + " foods, prestige point: " + prestigePoint + ", effect: " + effect.toString();
    }

    /**
     * @return a list of texture paths for rendering this building card, including its front image, effect textures, and detail images for cost and prestige points
     */
    @Override
    public List<String> getTexturePaths() {
        List<String> paths = new ArrayList<>();

        List<String> front = AssetResolver.getTextures("card.building.front");
        if (!front.isEmpty()) {
            final String era = String.valueOf(getEra());
            front.stream().map(s -> s.replace("{era}", era)).forEach(paths::add);
        } else {
            paths.add(String.format("proprietary/cards_fronts/building_%d.png", getEra()));
        }

        paths.addAll(effect.getTexturePaths());

        List<String> food = AssetResolver.getTextures("card.building.food");
        if (!food.isEmpty()) {
            final String c = String.valueOf(cost);
            food.stream().map(s -> s.replace("{cost}", c)).forEach(paths::add);
        } else {
            paths.add(String.format("proprietary/cards_details/building_food_%d.png", cost));
        }

        List<String> pp = AssetResolver.getTextures("card.building.pp");
        if (!pp.isEmpty()) {
            final String p = String.valueOf(prestigePoint);
            pp.stream().map(s -> s.replace("{pp}", p)).forEach(paths::add);
        } else {
            paths.add(String.format("proprietary/cards_details/building_pp_%d.png", prestigePoint));
        }

        return paths;
    }

    /**
     * @inheritDoc
     */
    @Override
    public String getName() {
        String n = AssetResolver.getName("card.building");
        return n == null ? "Building Card" : n;
    }

    /**
     * @inheritDoc
     */
    @Override
    public String getDescription() {
        return effect.getDescription();
    }
}
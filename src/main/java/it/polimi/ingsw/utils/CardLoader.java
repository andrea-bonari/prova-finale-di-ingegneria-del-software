package it.polimi.ingsw.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.model.cards.building.BuildingEffect;
import it.polimi.ingsw.model.cards.building.onaddingcardeffect.FoodPerInventorPair;
import it.polimi.ingsw.model.cards.building.onaddingcardeffect.SixDifferentCharacterSetFoodEffect;
import it.polimi.ingsw.model.cards.building.onendgameeffect.Add25Points;
import it.polimi.ingsw.model.cards.building.onendgameeffect.AddPPType;
import it.polimi.ingsw.model.cards.building.onendgameeffect.DoubleBuilderPP;
import it.polimi.ingsw.model.cards.building.onendgameeffect.SixDifferentCharacterSetPPEffect;
import it.polimi.ingsw.model.cards.building.oneventcard.*;
import it.polimi.ingsw.model.cards.building.onEndRoundEffect;
import it.polimi.ingsw.model.cards.building.onEndTurnEffect;
import it.polimi.ingsw.model.cards.BuildingCard;
import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.model.cards.character.*;
import it.polimi.ingsw.model.cards.event.CavePaintingEventCard;
import it.polimi.ingsw.model.cards.event.HuntEventCard;
import it.polimi.ingsw.model.cards.event.ShamanRitualEventCard;
import it.polimi.ingsw.model.cards.event.SustenanceEventCard;
import it.polimi.ingsw.model.cards.OfferCard;
import it.polimi.ingsw.model.cards.visitors.character.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class responsible for loading cards from JSON configuration files.<p>
 * This class parses external JSON resources and converts them into the corresponding in-memory object
 * used in the game model ({@link OfferCard}, {@link Card} and its subclasses).<p>
 * The loader supports different categories of cards:
 * <ul>
 *     <li>Offer cards: define available actions during a turn</li>
 *     <li>Character cards: represent tribe members with specific abilities</li>
 *      <li>Building cards: provide passive or triggered effects</li>
 *     <li>Event cards: define game events and their effects</li>
 * </ul><p>
 * Card definitions are read from JSON files located in the resource folder.<p>
 * Note: the methods assume that the JSON structure is valid and consistent with
 * the expected schema. Invalid or unexpected values may result in runtime exceptions.
 */
public class CardLoader {
    /**
     * Loads all OfferCard from the corresponding JSON file.<p>
     * Each JSON entry is parsed and converted into as {@link OfferCard} instance,
     * with the appropriate Action based on the specified action type.
     *
     * @return a list of {@link OfferCard} objects representing the path
     * @throws IOException if an error occurs while reading or parsing the JSON file
     */
    public static List<OfferCard> loadPath() throws IOException {
        List<OfferCard> result = new ArrayList<>();

        JsonNode jsonArray = readJson("path_card.json").get("path_card");

        for (JsonNode node : jsonArray)
            result.add(new OfferCard(
                    node.get("id").asText().charAt(0),
                    node.path("playersNumber").asInt(),
                    node.path("foodAmount").asInt(0),
                    node.path("upperAmount").asInt(0),
                    node.path("lowerAmount").asInt(0)));

        return result;
    }

    /**
     * Loads all tribe-related cards from the JSON configuration file.<p>
     * The method aggregate all cards into a single list.<p>
     * This includes:
     * <ul>
     *     <li>Character cards</li>
     *      <li>Building cards: instantiated with their associated effects</li>
     *     <li>Event cards: instantiated based on the event type</li>
     * </ul>
     *
     * @return a list containing all loaded {@link Card} objects
     * @throws IOException if an error occurs while reading or parsing the JSON file
     */
    public static List<Card> loadTribeCard() throws IOException {
        List<Card> result = new ArrayList<>();
        int cont = 1;

        JsonNode root = readJson("tribe_card.json");

        //CHARACTER PARSING
        for (JsonNode node : root.get("character_card"))
            result.add(parseCharacter(node, "CARD_" + cont++));

        //EVENT PARSING
        for (JsonNode node : root.get("event_card"))
            result.add(parseEvent(node, "CARD_" + cont++));

        //BUILDING PARSING
        for (JsonNode node : root.get("building_card"))
            result.add(parseBuilding(node, "CARD_" + cont++));

        return result;
    }

    /**
     * Parses a JSON node representing a character card and create corresponding {@link Card} instance.<p>
     * The concrete card type is determined by the value of the {@code type} filled in the JSON object.
     *
     * @param node the JSON node containing the character card definition
     * @param id   the unique ID assigned to the card
     * @return the instantiated character card
     * @throws IllegalStateException if the character type isn't recognized
     */
    private static Card parseCharacter(JsonNode node, String id) {
        int era = node.get("era").asInt();
        int players = node.get("players").asInt();
        String type = node.get("type").asText();

        return switch (type.toUpperCase()) {
            case "HUNTER" -> new HunterCard(era, id, players, node.get("food").asBoolean(false));
            case "GATHERER" -> new GathererCard(era, id, players);
            case "ARTIST" -> new ArtistCard(era, id, players);
            case "INVENTOR" ->
                    new InventorCard(era, id, players, InventorCard.InventorIconType.valueOf(node.get("icon").asText()));
            case "SHAMAN" -> new ShamanCard(era, id, players, node.get("stars").asInt());
            case "BUILDER" ->
                    new BuilderCard(era, id, players, node.get("discount").asInt(), node.get("points").asInt());
            default -> throw new IllegalStateException("Unexpected value: " + type);
        };
    }

    /**
     * Parses a JSON node representing an event card and create corresponding {@link Card} instance.<p>
     * The concrete event type is determined by the value of the {@code type} filled in the JSON object.
     *
     * @param node the JSON node containing the event card definition
     * @param id   the unique ID assigned to the card
     * @return the instantiated event card
     * @throws IllegalStateException if the event type isn't recognized
     */
    private static Card parseEvent(JsonNode node, String id) {
        int era = node.get("era").asInt();
        boolean isFinal = node.get("final").asBoolean(false);
        String type = node.get("type").asText();

        return switch (type.toUpperCase()) {
            case "CAVE_PAINTING" ->
                    new CavePaintingEventCard(era, id, isFinal, node.get("min").asInt(), node.get("reward").asInt(), node.get("penalty").asInt());
            case "HUNT" -> new HuntEventCard(era, id, isFinal, node.get("points").asInt());
            case "SHAMAN_RITUAL" ->
                    new ShamanRitualEventCard(era, id, isFinal, node.get("reward").asInt(), node.get("penalty").asInt());
            case "SUSTENANCE" -> new SustenanceEventCard(era, id, isFinal, node.get("penalty").asInt());
            default -> throw new IllegalStateException("Unexpected value: " + node.get("type").asText().toUpperCase());
        };
    }

    /**
     * Parses a JSON node representing a building card and create corresponding {@link Card} instance
     * with its associated {@link BuildingEffect}.<p>
     * The effect is selected according to the value of the {@code effect} field in the JSON object.
     *
     * @param node the JSON node containing the building card definition
     * @param id   the unique ID assigned to the card
     * @return the instantiated building card
     * @throws IllegalStateException if the building effect type isn't recognized
     */
    private static Card parseBuilding(JsonNode node, String id) {
        int era = node.get("era").asInt();
        int cost = node.get("cost").asInt();
        int prestige = node.get("prestige").asInt();
        String type = node.get("effect").asText();

        BuildingEffect effect = switch (type.toUpperCase()) {
            case "SIX_DIFFERENT_SET_FOOD" -> new SixDifferentCharacterSetFoodEffect();
            case "FOOD_PER_PAIR" -> new FoodPerInventorPair();
            case "ADD_25_PP" -> new Add25Points();
            case "ADD_PP_TYPE" -> new AddPPType(node.get("amount").asInt(), collectorParser(node.get("type").asText()));
            case "DOUBLE_BUILDER" -> new DoubleBuilderPP();
            case "SIX_DIFFERENT_SET_PP" -> new SixDifferentCharacterSetPPEffect();
            case "ON_HUNT_EVENT" -> new onHuntingEventEffect();
            case "ON_PAINTING_EVENT" -> new onPaintingEventEffect();
            case "ON_SHAMAN_EVENT_DOUBLE_PRESTIGE" -> new onShamanEventDoublePrestige();
            case "ON_SHAMAN_EVENT_NO_PENALTY" -> new onShamanEventNoPenaltyEffect();
            case "ON_SHAMAN_EVENT_EXTRA_STARS" -> new onShamanEventThreeStarsEffect();
            case "ON_SUSTENANCE_EVENT" -> new onSustenanceEventEffect(collectorParser(node.get("type").asText()));
            case "ON_END_ROUND" -> new onEndRoundEffect(new OfferCard('0', 5, 0, 1, 0));
            case "ON_END_TURN" -> new onEndTurnEffect(1);
            default -> throw new IllegalArgumentException("Unknown building effect type: " + type);
        };

        return new BuildingCard(era, id, cost, prestige, effect);
    }

    /**
     * Create appropriated {@link CharacterTypeCollector} implementation based on
     * the specified character type.
     *
     * @param type the character type read from the JSON
     * @return the corresponding {@link CharacterTypeCollector}
     * @throws IllegalArgumentException if the character type isn't recognized
     */
    private static CharacterTypeCollector collectorParser(String type) {
        return switch (type.toUpperCase()) {
            case "BUILDER" -> new BuilderCollector();
            case "INVENTOR" -> new InventorCollector();
            case "GATHERER" -> new GathererCollector();
            case "SHAMAN" -> new ShamanCollector();
            case "ARTIST" -> new ArtistCollector();
            case "HUNTER" -> new HunterCollector();
            default -> throw new IllegalArgumentException("Unknown character type: " + type);
        };
    }

    /**
     * Read a JSON resource file from the classpath and converts it into a Jackson {@link JsonNode} tree.
     *
     * @param resourceName the name of the JSON resource file
     * @return the root node of the parsed JSON document
     * @throws IOException if the resource cannot be found or parsed
     */
    private static JsonNode readJson(String resourceName) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        InputStream stream = CardLoader.class.getClassLoader().getResourceAsStream(resourceName);
        if (stream == null)
            stream = CardLoader.class.getResourceAsStream('/' + resourceName);

        if (stream == null)
            throw new IOException("Resource not found on classpath: " + resourceName);

        try (InputStream s = stream) {
            return mapper.readTree(s);
        }
    }
}
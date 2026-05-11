package it.polimi.ingsw.Utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.Enums.InventorIconType;
import it.polimi.ingsw.Model.Cards.Building.BuildingEffect;
import it.polimi.ingsw.Model.Cards.Building.OnAddingCardEffect.FoodPerInventorPair;
import it.polimi.ingsw.Model.Cards.Building.OnAddingCardEffect.SixDifferentCharacterSetFoodEffect;
import it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect.Add25Points;
import it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect.AddPPType;
import it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect.DoubleBuilderPP;
import it.polimi.ingsw.Model.Cards.Building.OnEndGameEffect.SixDifferentCharacterSetPPEffect;
import it.polimi.ingsw.Model.Cards.Building.OnEventCard.*;
import it.polimi.ingsw.Model.Cards.Building.onEndRound;
import it.polimi.ingsw.Model.Cards.Building.onEndTurn;
import it.polimi.ingsw.Model.Cards.BuildingCard;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.Character.*;
import it.polimi.ingsw.Model.Cards.Event.CavePaintingEventCard;
import it.polimi.ingsw.Model.Cards.Event.HuntEventCard;
import it.polimi.ingsw.Model.Cards.Event.ShamanRitualEventCard;
import it.polimi.ingsw.Model.Cards.Event.SustenanceEventCard;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.*;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class responsible for loading cads from JSON configuration files.<p>
 * This class parses external JSON resource and converts them into the corresponding in-memory object
 * used in the game model ({@link OfferCard}, {@link Card} and its subclasses).<p>
 * The loader supports different categories of cards:
 * <ul>
 *     <li>Offer cards: define available action during a turn</li>
 *     <li>Character cards: represent tribe members with specific abilities</li>
 *      <li>Building cards: provide passive or triggered effects</li>
 *     <li>Event cards: define game event and their effects</li>
 * </ul><p>
 * Card definitions are read from JSON file located in the resource folder.<p>
 * Note: the method assume that the JSON structure is valid and consistent with
 * the expected schema. Invalid or unexpected values may result in runtime exceptions.
 */
public class CardLoader
{
	/**
	 * Loads all OfferCard from the corresponding JSON file.<p>
	 * Each JSON entry is parsed and converted into as {@link OfferCard} instance,
	 * with the appropriate Action based on the specified action type.
	 * @return a list of {@link OfferCard} objects representing the path
	 * @throws IOException if an error occurs while reading or parsing the JSON file
	 */
	public static List<OfferCard> loadPath() throws IOException
	{
		List<OfferCard> result=new ArrayList<>();

		JsonNode jsonArray=readJson("path_card.json").get("path_card");

		for(JsonNode node:jsonArray)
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
	 * @return a list contains all loaded {@link Card} objects
	 * @throws IOException if an error occurs while reading or parsing the JSON file
	 */
	public static List<Card> loadTribeCard() throws IOException
	{
		List<Card> result=new ArrayList<>();
		int cont=1;

		JsonNode root=readJson("tribe_card.json");

		//CHARACTER PARSING
		for(JsonNode node:root.get("character_card"))
			result.add(parseCharacter(node, "CHARD_"+cont++));

		//EVENT PARSING
		for(JsonNode node:root.get("event_card"))
			result.add(parseEvent(node, "CHARD_"+cont++));

		//BUILDING PARSING
		for(JsonNode node:root.get("building_card"))
			result.add(parseBuilding(node, "CHARD_"+cont++));

		return result;
	}

	private static Card parseCharacter(JsonNode node, String id)
	{
		int era=node.get("era").asInt();
		int players=node.get("players").asInt();
		String type=node.get("type").asText();

		return switch(type.toUpperCase())
		{
			case "HUNTER" -> new HunterCard(era, id, players, node.get("food").asBoolean(false));
			case "GATHERER" -> new GathererCard(era, id, players);
			case "ARTIST" -> new ArtistCard(era, id , players);
			case "INVENTOR" -> new InventorCard(era, id, players, InventorIconType.valueOf(node.get("icon").asText()));
			case "SHAMAN" -> new ShamanCard(era, id, players, node.get("stars").asInt());
			case "BUILDER" -> new BuilderCard(era, id, players, node.get("discount").asInt(), node.get("points").asInt());
			default -> throw new IllegalStateException("Unexpected value: " + type);
		};
	}

	private static Card parseEvent(JsonNode node, String id)
	{
		int era=node.get("era").asInt();
		boolean isFinal=node.get("final").asBoolean(false);
		String type=node.get("type").asText();

		return switch(type.toUpperCase())
		{
			case "CAVE_PAINTING" -> new CavePaintingEventCard(era, id, isFinal, node.get("min").asInt(), node.get("reward").asInt(), node.get("penalty").asInt());
			case "HUNT" -> new HuntEventCard(era, id, isFinal, node.get("points").asInt());
			case "SHAMAN_RITUAL" -> new ShamanRitualEventCard(era, id, isFinal, node.get("reward").asInt(), node.get("penalty").asInt());
			case "SUSTENANCE" -> new SustenanceEventCard(era, id, isFinal, node.get("penalty").asInt());
			default -> throw new IllegalStateException("Unexpected value: " + node.get("type").asText().toUpperCase());
		};
	}

	private static Card parseBuilding(JsonNode node, String id)
	{
		int era=node.get("era").asInt();
		int cost=node.get("cost").asInt();
		int prestige=node.get("prestige").asInt();
		String type=node.get("effect").asText();

		BuildingEffect effect=switch(type.toUpperCase())
		{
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
			case "ON_END_ROUND" -> new onEndRound(new OfferCardDTO(' ', null, 0, 1, 0));
			case "ON_END_TURN" -> new onEndTurn(1);
			default -> throw new IllegalArgumentException("Unknown building effect type: "+type);
		};

		return new BuildingCard(era, id, cost, prestige, effect);
	}

	private static CharacterTypeCollector collectorParser(String type)
	{
		return switch(type.toUpperCase())
		{
			case "BUILDER" -> new BuilderCollector();
			case "INVENTOR" -> new InventorCollector();
			case "GATHERER" -> new GathererCollector();
			case "SHAMAN" -> new ShamanCollector();
			case "ARTIST" -> new ArtistCollector();
			case "HUNTER" -> new HunterCollector();
			default -> throw new IllegalArgumentException("Unknown character type: "+type);
		};
	}

	private static JsonNode readJson(String resourceName) throws IOException
	{
		ObjectMapper mapper=new ObjectMapper();
		InputStream stream=CardLoader.class.getClassLoader().getResourceAsStream(resourceName);
		if(stream!=null)
		{
			try(stream)
			{
				return mapper.readTree(stream);
			}
		}

		File file=new File("resources/"+resourceName);
		if(!file.exists())
			file=new File("Mesos/resources/"+resourceName);

		return mapper.readTree(file);
	}
}
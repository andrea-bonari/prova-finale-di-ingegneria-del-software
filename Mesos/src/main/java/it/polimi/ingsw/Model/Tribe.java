package it.polimi.ingsw.Model;

import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardCounterVisitor;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterTypeCollector;
import it.polimi.ingsw.Model.Cards.Visitors.Character.InventorCollector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Represents the player's tribe during the game.<p>
 * Provides utility methods to query and manage cards, filtering, and calculating game-related values.
 */
public class Tribe
{
	private final List<TribeCard> cards;

	public Tribe()
	{
		this.cards=new ArrayList<TribeCard>();
	}

	//general methods
	public void addCard(TribeCard card) {cards.add(card);}
	public List<TribeCard> getCards() {return Collections.unmodifiableList(cards);}

	/**
	 * Return all character cards it the tribe.
	 * @return unmodifiable list of {@link CharacterCard}
	 */
	public List<CharacterCard> getCharacters()
	{
		return cards.stream()
					.flatMap(c->c.asCharacter().stream())
					.collect(Collectors.toUnmodifiableList());
	}

	/**
	 * Return all building cards it the tribe.
	 * @return unmodifiable list of {@link BuildingCard}
	 */
	public List<BuildingCard> getBuildings()
	{
		return cards.stream()
					.flatMap(c->c.asBuilding().stream())
					.collect(Collectors.toUnmodifiableList());
	}

    /**
     * Count all Character cards in Tribe and return the counter
     * @return CharacterCardCounterVisitor object with all the info
     */
    public CharacterCardCounterVisitor countAll() {
        CharacterCardCounterVisitor counter = new CharacterCardCounterVisitor();
        getCharacters().forEach(c -> c.accept(counter));
        return counter;
    }

	/**
	 * Count all {@link CharacterCard} of a given type.
	 * @param type supplier of a {@link CharacterTypeCollector}
	 * @return number of character cards of the specified type
	 */
	public int countCharacterType(CharacterTypeCollector type)
	{
		return getCharacterType(type).size();
	}

	/**
	 * Return all character of a given type.
	 * @param collector the {@link CharacterTypeCollector} to collect all objects of the same type
	 * @return list of {@link CharacterCard} of the specified type
	 */
	public List<CharacterCard> getCharacterType(CharacterTypeCollector collector)
	{
		getCharacters().forEach(c -> c.accept(collector));
        return collector.getCollected();
	}

	//builder
	/**
	 * Calculates the total builder discount provided by the all cards in the tribe.
	 * @return total builder discount value
	 */
	public int getBuilderDiscount()
	{
		return cards.stream()
				.mapToInt(TribeCard::getBuilderDiscount)
				.sum();
	}

	//shaman
	/**
	 * Calculates the total number of ritual icons in the tribe.
	 * @return total ritual icon count
	 */
	public int getTotalShamanIcons()
	{
		return cards.stream()
				.mapToInt(TribeCard::getRitualIcons)
				.sum();
	}

	//points

	/**
	 * Calculate the total score of the tribe<p>
	 * The score isc computed as:
	 * <ul>
	 *     <li>Inventor score base on distinct invention icons</li>
	 *     <li>10 points every 2 artist</li>
	 *     <li>Sum of every prestige points from all cards</li>
	 * </ul>
	 * @return the total score of the tribe
	 */
	public int calculateScore()
	{
		return calculateInventorsScore()
				+(countAll().getArtistNumber()/2)*10
				+cards.stream()
				.mapToInt(TribeCard::getPrestigePoint).sum();
	}

	/**
	 * Calculate the score contribution of inventor characters.<p>
	 * The score is equal to:
	 * <pre>
	 *     number_of_inventors * number_of_distinct_invention_icons
	 * </pre>
	 * @return inventor score
	 */
	private int calculateInventorsScore()
	{
		List<CharacterCard> inventors=getCharacterType(new InventorCollector());

		int distinctIcons=(int) inventors.stream()
				.map(CharacterCard::getInventionIcon)
				.filter(icon -> icon!=null)
				.distinct()
				.count();

		return inventors.size()*distinctIcons;
	}
}
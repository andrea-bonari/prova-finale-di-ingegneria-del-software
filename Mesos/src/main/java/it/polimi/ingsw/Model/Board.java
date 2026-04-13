package it.polimi.ingsw.Model;

import it.polimi.ingsw.Model.Cards.Card;

import java.util.ArrayList;
import java.util.List;

/**
 * Represent the two rows of the game (upper and lower).
 */
public class Board
{
	private final List<Card> upperRow;
	private final List<Card> lowerRow;

	public Board()
	{
		this.upperRow=new ArrayList<>();
		this.lowerRow=new ArrayList<>();
	}

	public List<Card> getUpperRow() {return upperRow;}
	public List<Card> getLowerRow() {return lowerRow;}

	public void addToUpperRow(Card card) {upperRow.add(card);}
	public void addToLowerRow(Card card) {lowerRow.add(card);}

	/**
	 * Remove and return the card in the specified position in the upper row.
	 * @param index index of the card to remove
	 * @return the removed card
	 * @throws IndexOutOfBoundsException if the index is out of range
	 */
	public Card removeFromUpperRow(int index)
	{
		return upperRow.remove(index);
	}

	/**
	 * Remove the specified card in the upper row.
	 * @param card the card to remove
	 * @throws NullPointerException if the specified element is null
	 */
	public void removeFromUpperRow(Card card)
	{
		upperRow.remove(card);
	}

	/**
	 * Remove and return the card in the specified position in the lower row.
	 * @param index index of the card to remove
	 * @return he removed card
	 * @throws IndexOutOfBoundsException if the index is out of range
	 */
	public Card removeFromLowerRow(int index)
	{
		return lowerRow.remove(index);
	}

	/**
	 * Remove from the lower row only buildings cards
	 */
	public void discardLowerBuildings()
	{
		lowerRow.removeIf(Card::isBuilding);
	}

	/**
	 * Remove from the lower row only event and character cards
	 */
	public void discardLowerRowNoBuildings()
	{
		lowerRow.removeIf(c -> !c.isBuilding());
	}

	/**
	 * Move all no-building cards from the upper row to the lower row.<p>
	 * Used during the new round setup.
	 */
	public void moveToLowerRow()
	{
		List<Card> toMove=upperRow.stream().filter(c -> !c.isBuilding()).toList();

		upperRow.removeAll(toMove);
		lowerRow.addAll(toMove);
	}
}
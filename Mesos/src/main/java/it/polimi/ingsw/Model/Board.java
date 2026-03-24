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
	public Card removeFromUpperRow(int index) {return upperRow.remove(index);}

	/**
	 * Remove and return the card in the specified position in the lower row.
	 * @param index index of the card to remove
	 * @return he removed card
	 * @throws IndexOutOfBoundsException if the index is out of range
	 */
	public Card removeFromLowerRow(int index) {return lowerRow.remove(index);}
}
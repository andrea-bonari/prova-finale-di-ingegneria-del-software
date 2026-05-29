package it.polimi.ingsw.View.TUI;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.Model.Cards.Card;

import java.util.*;

/**
 * Handles all console input reading for the TUI.<p>
 * This class know nothing about networking on rendering: it read raw input
 * from {@link Scanner}, validates it and returns typed results.
 * Error message are delegating to {@link TUIRenderer} so that formatting stays centralised.
 */
public class InputHandler 
{
	private final Scanner scanner;
	private final TUIRenderer renderer;

	public InputHandler(Scanner scanner, TUIRenderer renderer)
	{
		this.scanner=scanner;
		this.renderer=renderer;
	}

	//GENERIC INPUT
	/**
	 * Blocks until the user types exactly one character that belongs to {@code valid}.
	 * @param valid list of valid characters
	 * @return the chosen character
	 */
	public char readValidChar(List<Character> valid)
	{
		renderer.showPrompt();
		while(true)
		{
			String line=scanner.nextLine().trim();
			if(line.length()==1 && valid.contains(line.charAt(0)))
				return line.charAt(0);

			renderer.showInvalidInput();
		}
	}

	/**
	 * Reads a non-blank line, re-prompting on empty input.
	 * @param errorMessage message to display if input is empty
	 */
	public String readNonBlankLine(String errorMessage)
	{
		while(true)
		{
			renderer.showPrompt();
			String line=scanner.nextLine().trim();

			if(!line.isEmpty())
				return line;

			renderer.showError(errorMessage);
		}
	}

	/**
	 * Blocks until the user presses Enter.
	 */
	public void readReturn()
	{
		renderer.showPrompt();
		scanner.nextLine();
	}

	//DOMAIN SPECIFIC INPUT
	/**
	 * Asks the player to choose a free path card and returns its ID character.
	 * @param state actual state of the game
	 * @return the character chose
	 */
	public char readTotemPlacement(GameDTO state)
	{
		List<OfferCardDTO> freeCards=state.path().stream()
			.filter(p -> p.occupantID()==null)
			.toList();

		List<Character> validIDs=freeCards.stream()
			.map(OfferCardDTO::id)
			.toList();

		renderer.showPathCardsPrompt(freeCards, state);
		return readValidChar(validIDs);
	}

	/**
	 * Asks a player to choose cards from the upper/lower rowa.
	 * @param state current game state (used to read the rows)
	 * @param cards full card catalogue (used to filter out event cards)
	 * @param upperAmount how many cards must be picked from the upper row
	 * @param lowerAmount how many cards must be picked from the lower row
	 * @return the set of chosen card IDs
	 */
	public Set<String> readCardPicks(GameDTO state, HashMap<String, Card> cards ,int upperAmount, int lowerAmount)
	{
		Map<Integer, String> pickableUpper=buildPickable(state.upperRow(), cards, upperAmount>0);
		Map<Integer, String> pickableLower=buildPickable(state.lowerRow(), cards, lowerAmount>0);

		renderer.showPickCardsPrompt(upperAmount, lowerAmount, pickableUpper, pickableLower);

		return pickCards(pickableUpper, pickableLower, upperAmount, lowerAmount);
	}

	/**
	 * Interactive loop that collects the exact number of cards requested.
	 * @param upperRow
	 * @param lowerRow
	 * @param upperAmount
	 * @param lowerAmount
	 * @return
	 */
	private Set<String> pickCards(Map<Integer, String> upperRow, Map<Integer, String> lowerRow, int upperAmount, int lowerAmount)
	{
		Set<String> chosen=new HashSet<>();
		int pickedUpper=0, pickedLower=0;

		while(pickedUpper<upperAmount || pickedLower<lowerAmount)
		{
			renderer.showPickRowPrompt(pickedUpper<upperAmount, pickedLower<lowerAmount);

			String[] parts=scanner.nextLine().trim().split(" ");
			if(parts.length!=2)
			{
				renderer.showError("Format: <u/l> <position> e.g. 'u 2'");
				continue;
			}

			String row=parts[0];
			int index;

			try
			{
				index=Integer.parseInt(parts[1]);
			}
			catch(NumberFormatException e)
			{
				renderer.showError("Invalid input format!");
				continue;
			}

			switch(row.toUpperCase()) 
			{
				case "U" -> {
					if(pickedUpper>=upperAmount) renderer.showError("No more cards to pick from upper row.");
					else if(!upperRow.containsKey(index)) renderer.showError("Invalid upper position.");
					else
					{
						chosen.add(upperRow.get(index));
						upperRow.remove(index);
						pickedUpper++;
					}
				}
				case "L" -> {
					if(pickedLower>=lowerAmount) renderer.showError("No more cards to pick from lower row.");
					else if(!lowerRow.containsKey(index)) renderer.showError("Invalid lower position.");
					else
					{
						chosen.add(lowerRow.get(index));
						lowerRow.remove(index);
						pickedLower++;
					}
				}
				default -> renderer.showError("Row must be 'u' or 'l'.");
			}
		}

		return chosen;
	}

	//HELPERS
	/**
	 * Builds a position->id map for one row, excluding event cards.
	 * @param row the row to use
	 * @param cards lockup table of all cards
	 * @param active
	 * @return a map built on the row card, an empty map if {@code active} is false
	 */
	private Map<Integer, String> buildPickable(List<String> row, HashMap<String, Card> cards, boolean active)
	{
		if(!active) return Collections.emptyMap();

		Map<Integer, String> map=new LinkedHashMap<>();
		for(int i=0; i<row.size(); i++)
		{
			String id=row.get(i);
			if(!cards.get(id).isEvent())
				map.put(i+1, id);
		}

		return map;
	}
}
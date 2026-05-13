package it.polimi.ingsw.View.TUI;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyDTO;
import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.DTOs.PlayerDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.View.ViewInterface;

import java.io.IOException;
import java.util.*;

/**
 * Text-based user interface (TUI) implementation of the game's view.
 * <p>
 * This class connects the input reader, an internal event bus and the
 * various {@code Phase} implementations to present and interact with the
 * game through the console.
 */
public class TUI implements ViewInterface
{
	//String formatting
	private static final String RESET	="\u001B[0m";
	private static final String BOLD	="\u001B[1m";
	private static final String CYAN	="\u001B[36m";
	private static final String YELLOW	="\u001B[33m";
	private static final String GREEN	="\u001B[32m";
	private static final String RED		="\u001B[31m";
	private static final String ORANGE	="\u001B[38;5;208m";
	private static final String BLUE	="\u001B[34m";

	private GameDTO lastState;
	private Player me;

	private List<Card> cards;
	private List<OfferCard> path;

	private final Scanner scanner=new Scanner(System.in);

	public TUI() throws IOException {}

	/**
	 * Provides the dependencies that are not available at construction time
	 * (resolved after login, when the server confirm the player identity).
	 * @param me the local player model
	 * @param cards full tribeCard catalogue (for name/type lookup)
	 * @param path full offerCard catalogue (for offer rendering)
	 */
	public void setDependencies(Player me, List<Card> cards, List<OfferCard> path)
	{
		this.me=me;
		this.cards=cards;
		this.path=path;
	}

	//UPDATE DTO
	@Override
	public synchronized void update(GameDTO state)
	{
		lastState=state;
		showGame();
	}

	//LOGIN
	@Override
	public String requirePlayerUsername(boolean retry)
	{
		clear();
		System.out.println(retry?"Username take. Enter Username: ":"Enter username: ");

		return scanner.nextLine().trim();
	}

	//ACTION REQUEST
	@Override
	public int askPlaceTotem()
	{
		System.out.println("ACTION REQUEST: Place totem on a free path card.");

		List<OfferCardDTO> freeIDs=lastState.path().stream()
				.filter(p -> p.occupantID()==null)
				.toList();

		List<Character> validIDs=freeIDs.stream()
				.map(OfferCardDTO::id)
				.toList();

		System.out.println("Available path card");
		printPath(freeIDs);

		return readValidChar(validIDs)-'a';
	}

	@Override
	public Set<String> askTakeCards(int upperAmount, int lowerAmount)
	{
		String upper=upperAmount>0?upperAmount+" cards from the upper row":"";
		String lower=lowerAmount>0?lowerAmount+" cards from the lower row":"";

		System.out.println("ACTION REQUEST: Choose "+upper+" "+lower);

		Map<Integer, String> pickableUpper=new LinkedHashMap<>();
		Map<Integer, String> pickableLower=new LinkedHashMap<>();

		if(upperAmount>0)
		{
			for(int i=0; i<lastState.upperRow().size(); i++)
			{
				String id=lastState.upperRow().get(i);
				if(!getCardInfo(id).startsWith("EVENT"))
					pickableUpper.put(i+1, id);
			}
		}

		if(lowerAmount>0)
		{
			for(int i=0; i<lastState.lowerRow().size(); i++)
			{
				String id=lastState.lowerRow().get(i);
				if(!getCardInfo(id).startsWith("EVENT"))
					pickableLower.put(i+1, id);
			}
		}

		return pickCards(pickableUpper, pickableLower, upperAmount, lowerAmount);
	}

	//DISPLAY
	@Override
	public synchronized void showGame()
	{
		clear();

		printHeader();

		System.out.println(BOLD+"UPPER ROW:"+RESET);
		printRow(lastState.upperRow(), "U");
		System.out.println(BOLD+"LOWER ROW:"+RESET);
		printRow(lastState.lowerRow(), "L");

		System.out.println(BOLD+"PATH:"+RESET);
		printPath(lastState.path());

		System.out.print(BOLD+"MY HAND:"+RESET);
		printMyHand();

		System.out.print(BOLD+"OTHERS PLAYER:"+RESET);
		printOthersHand();
	}

	private void printHeader()
	{
		System.out.printf("%sROUND: %d/10 | ERA: %d | TURN: %s%s%n",
				BOLD, lastState.round(), lastState.era(), lastState.players().getFirst().nickname(), RESET);
	}

	private void printRow(List<String> row, String prefix)
	{
		for(int i=0; i<row.size(); i++)
		{
			String cardInfo=getCardInfo(row.get(i));

			System.out.printf("%s\t%s%d) %s%s%s%n",
					CYAN, prefix.toUpperCase(), i+1, colorCard(cardInfo), cardInfo, RESET);
		}
	}

	private void printPath(List<OfferCardDTO> p)
	{
		for(OfferCardDTO offerCardDTO : p)
		{
			OfferCard oc=path.get(offerCardDTO.id()-'a');
			String occupant=offerCardDTO.occupantID()!=null
					?RED+"[occupied by: "+nicknameOf(offerCardDTO.occupantID())+"]"+RESET
					:"";

			System.out.printf("%s\t%c) %s %s%s%n",
					CYAN, offerCardDTO.id(), occupant, oc.toString(), RESET);
		}
	}

	private void printMyHand()
	{
//		System.out.printf("%sPRESTIGE: %d | FOOD: %d%s%n",
//				BOLD, me.prestige(), me.food(), RESET);
//
//		printRow(me.tribe(), "");
	}

	private void printOthersHand()
	{
		for(PlayerDTO p: lastState.players())
		{
			System.out.printf("%sPLAYER:%s | PRESTIGE: %d | FOOD: %d%s%n",
					BOLD, p.nickname(), p.prestige(), p.food(), RESET);

			printRow(p.tribe(), "");

			System.out.println();
		}
	}

	@Override
	public void showMessage(String msg)
	{
		System.out.println(CYAN+msg+RESET);
	}

	@Override
	public void showError(String error)
	{
		System.out.println(RED+error+RESET);
	}

	//Input validator
	private char readValidChar(List<Character> valid)
	{
		System.out.print(BOLD+"> "+RESET);
		
		while(true)
		{
			String line=scanner.nextLine().trim();

			if(line.length()==1 && valid.contains(line.charAt(0)))
				return line.charAt(0);

			System.out.print(RED+"Invalid input!"+RESET+" Try again\n"+BOLD+"> "+RESET);
		}
	}

	private Set<String> pickCards(Map<Integer, String> upperPickable, Map<Integer, String> lowerPickable, int upperAmount, int lowerAmount)
	{
		Set<String> chosen=new HashSet<>();
		int pickedUpper=0, pickedLower=0;

		while(pickedUpper<upperAmount || pickedLower<lowerAmount)
		{
			System.out.printf(BOLD+"Pick from %s: "+RESET,
					(pickedUpper<upperAmount && pickedLower<lowerAmount)?"upper or lower":
							pickedUpper<upperAmount?"upper":"lower");

			String[] parts=scanner.nextLine().trim().split(" ");
			if(parts.length!=2)
			{
				showError("Format: <u/l> <position> e.g. 'u 2'"+RESET);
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
				showError("Invalid input format!");
				continue;
			}

			if(row.equals("u"))
			{
				if(pickedUpper>=upperAmount) showError("No more cards to pick from upper row.");
				else if(!upperPickable.containsKey(index)) showError("Invalid upper position.");
				else
				{
					chosen.add(upperPickable.get(index));
					upperPickable.remove(index);
					pickedUpper++;
				}
			}
			else if(row.equals("l"))
			{
				if(pickedLower>=lowerAmount) showError("No more cards to pick from lower row.");
				else if(!lowerPickable.containsKey(index)) showError("Invalid lower position.");
				else
				{
					chosen.add(lowerPickable.get(index));
					lowerPickable.remove(index);
					pickedLower++;
				}
			}
			else
				showError("Row must be 'u' or 'l'.");
		}

		return chosen;
	}

	//Helpers
	private String getCardInfo(String CardID)
	{
		return cards.stream().filter(c -> c.getId().equals(CardID)).map(Card::toString).findFirst().orElse("");
	}

	private String colorCard(String card)
	{
		if(card.startsWith("BUILDING,")) return GREEN;
		if(card.startsWith("EVENT")) return ORANGE;
		return BLUE;
	}

	private String nicknameOf(String id)
	{
		return lastState.players().stream()
				.filter(p -> p.id().equals(id))
				.map(PlayerDTO::nickname)
				.findFirst()
				.orElse("?");
	}
	
	private void clear()
	{
		System.out.println("\u001B[2J\u001B[H");
		System.out.flush();
	}

	private OfferCardDTO getAmount()
	{
		for(OfferCardDTO oc:lastState.path())
			if(oc.occupantID().equals(me.getId()))
				return oc;

		return null;
	}

	@Override
	public void showLobby(LobbyDTO lobby) {
		System.out.println(lobby);
	};
}
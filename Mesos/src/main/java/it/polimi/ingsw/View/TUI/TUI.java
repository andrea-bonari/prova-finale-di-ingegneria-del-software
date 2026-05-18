package it.polimi.ingsw.View.TUI;

import it.polimi.ingsw.Client.ClientPlayer;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.DTOs.PlayerDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Network.client.Session;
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

	//Local state
	private GameDTO lastState;
	private ClientPlayer me;
	private HashMap<String, Card> cards;
	private List<OfferCard> path;

	private final Scanner scanner=new Scanner(System.in);

	public TUI() throws IOException {}

	//ViewInterface - wiring
	/**
	 * Provides the dependencies that are not available at construction time
	 * (resolved after login, when the server confirm the player identity).
	 * @param me the local player model
	 * @param cards full tribeCard catalogue (for name/type lookup)
	 * @param path full offerCard catalogue (for offer rendering)
	 */
	public void setDependencies(ClientPlayer me, HashMap<String, Card> cards, List<OfferCard> path)
	{
		this.me=me;
		this.cards=cards;
		this.path=path;
	}

	//ViewInterface - display
	@Override
	public synchronized void update(GameDTO state)
	{
		lastState=state;
		showGame();
	}

	@Override
	public synchronized void updateLobbyStatus(LobbyStatusDTO dto)
	{
		clear();
		System.out.println(BOLD+"Lobby: "+dto.lobbyName()+RESET);
		System.out.println("Connected players: "+CYAN+dto.playerNames().size()+"/"+dto.maxPlayers()+RESET);

		for(String player:dto.playerNames()) {
			if(player.equals(me.getNickname())) System.out.println("\t>"+GREEN+player+" (you)"+RESET);
			else System.out.println("\t>"+CYAN+player+RESET);
		}

		System.out.println("\n"+YELLOW+"Waiting for others player..."+RESET);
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

	//ViewInterface - username
	@Override
	public String requirePlayerUsername(boolean retry)
	{
		clear();
		System.out.print(retry?"Username take. Enter Username: ":"Enter username: ");

		return scanner.nextLine().trim();
	}

	//ViewInterface - lobby selection
	@Override
	public void askLobbySelection(Session session, List<String> availableLobbies)
	{
		new Thread(() -> {
			try
			{
				clear();

				//Show available lobbies
				System.out.print(CYAN+"Games waiting for players: "+RESET);
				if(availableLobbies==null || availableLobbies.isEmpty())
					System.out.println(RED+"No game found."+RESET);
				else
					availableLobbies.forEach(name -> System.out.println("- "+GREEN+name+RESET));

				System.out.println("1) Create a new game\n2) Enter in an existing game");

				char choice=readValidChar(List.of('1', '2'));

				//Ask for lobby ID (create or join)
				String lobbyID;
				do
				{
					System.out.println("Insert lobby ID: ");
					System.out.print(BOLD+"> "+RESET);
					lobbyID=scanner.nextLine().trim();

					if(lobbyID.isEmpty())
						showError("Lobby ID cannot be null!");
				}
				while(lobbyID.isEmpty());

				int maxPlayers=0;
				if(choice=='1')
				{
					System.out.println("How many players (2-5):");
					maxPlayers=Character.getNumericValue(readValidChar(List.of('2', '3', '4', '5')));
				}

				session.setLobby(lobbyID, maxPlayers);

			}
			catch(Exception e)
			{
				showError("Impossible to connect to the lobby: "+e.getMessage());
			}
		}).start();
	}

	//ViewInterface - game actions
	@Override
	public void askPlaceTotem(Session session)
	{
		new Thread(() -> {
			try
			{
				session.placeTotem(placeTotemInput());
			}
			catch(Exception e)
			{
				showError("Failed to send action: "+e.getMessage());
			}
		}).start();
	}

	@Override
	public void askPickCards(Session session, int[] cardsAmount)
	{
		new Thread(() -> {
			try
			{
				session.takeCard(takeCardsInput(cardsAmount[0], cardsAmount[1]));
			}
			catch(Exception e)
			{
				showError("Failed to send action: "+e.getMessage());
			}
		}).start();
	}

	//INPUT
	private char placeTotemInput()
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

		return readValidChar(validIDs);
	}

	private Set<String> takeCardsInput(int upperAmount, int lowerAmount)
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
				if(!cards.get(id).isEvent())
					pickableUpper.put(i+1, id);
			}
		}

		if(lowerAmount>0)
		{
			for(int i=0; i<lastState.lowerRow().size(); i++)
			{
				String id=lastState.lowerRow().get(i);
				if(!cards.get(id).isEvent())
					pickableLower.put(i+1, id);
			}
		}

		return pickCards(pickableUpper, pickableLower, upperAmount, lowerAmount);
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

	//DISPLAY HELPERS
	private synchronized void showGame()
	{
		clear();

		printHeader();

		System.out.println(BOLD+"UPPER ROW:"+RESET);
		printRow(lastState.upperRow(), "U");
		System.out.println(BOLD+"LOWER ROW:"+RESET);
		printRow(lastState.lowerRow(), "L");

		System.out.println(BOLD+"PATH:"+RESET);
		printPath(lastState.path());

		System.out.print(BOLD+"MY HAND: "+RESET);
		printMyHand();

		System.out.println(BOLD+"OTHERS PLAYER:"+RESET);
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
			Card card=cards.get(row.get(i));

			System.out.printf("%s\t%s%d) %s%s%s%n",
					CYAN, prefix.toUpperCase(), i+1, colorCard(card), card.toString(), RESET);
		}
	}

	private void printPath(List<OfferCardDTO> p)
	{
		for(OfferCardDTO offerCardDTO : p)
		{
			if(offerCardDTO.id()=='0') continue;
			OfferCard oc=path.get(offerCardDTO.id()-'A');
			String occupant=offerCardDTO.occupantID()!=null
					?RED+"[occupied by: "+nicknameOf(offerCardDTO.occupantID())+"]"+RESET
					:"";

			System.out.printf("%s\t%c) %s %s%s%n",
					CYAN, offerCardDTO.id(), occupant, oc.toString(), RESET);
		}
	}

	private void printMyHand()
	{
		System.out.printf("%sPRESTIGE: %d | FOOD: %d%s%n",
				BOLD, me.getPrestigePoint(), me.getFood(), RESET);

		List<String> cardsID=me.getTribe().getCards().stream().map(Card::getId).toList();

		printRow(cardsID, "");
	}

	private void printOthersHand()
	{
		for(PlayerDTO p: lastState.players())
		{
			if(p.id().equals(me.getId())) continue;

			System.out.printf("%sPLAYER:%s | PRESTIGE: %d | FOOD: %d%s%n",
					BOLD, p.nickname(), p.prestige(), p.food(), RESET);

			printRow(p.tribe(), "");

			System.out.println();
		}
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


	//Helpers
	private String colorCard(Card card)
	{
		if(card.isBuilding()) return GREEN;
		if(card.isEvent()) return ORANGE;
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
}
package it.polimi.ingsw.View;

import it.polimi.ingsw.DTOs.ActionRequestDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.DTOs.PlayerDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Utils.CardLoader;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.*;

public class TUI implements ViewInterface
{
	private String playerID;
	private GameDTO lastState;
	private PlayerDTO me;
	private final List<Card> cards=CardLoader.loadTribeCard();
	private final List<OfferCard> path=CardLoader.loadPath();

	private final Scanner scanner=new Scanner(System.in);

	private Session controller;

	//String formatting
	private static final String RESET	="\u001B[0m";
	private static final String BOLD	="\u001B[1m";
	private static final String CYAN	="\u001B[36m";
	private static final String YELLOW	="\u001B[33m";
	private static final String GREEN	="\u001B[32m";
	private static final String RED		="\u001B[31m";
	private static final String ORANGE	="\u001B[38;5;208m";
	private static final String BLUE	="\u001B[34m";

	public TUI() throws IOException {}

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

	@Override
	public void setController(Session session)
	{
		this.controller = session;
	}

	@Override
	public synchronized void update(GameDTO state)
	{
		lastState=state;
		me=state.players().stream()
				.filter(p -> p.id().equals(playerID))
				.findFirst()
				.orElse(null);

		System.out.println(YELLOW+"GAME UPDATED"+RESET);
	}

	//PRINT SECTIONS
	public synchronized void printBoard()
	{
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

	public void printMyHand()
	{
		System.out.printf("%sPRESTIGE: %d | FOOD: %d%s%n",
				BOLD, me.prestige(), me.food(), RESET);

		printRow(me.tribe(), "");
	}

	public void printOthersHand()
	{
		for(PlayerDTO p: lastState.players())
		{
			System.out.printf("%sPLAYER:%s | PRESTIGE: %d | FOOD: %d%s%n",
					BOLD, p.nickname(), p.prestige(), p.food(), RESET);

			printRow(p.tribe(), "");

			System.out.println();
		}
	}

	//INPUT
	@Override
	public void request(ActionRequestDTO request)
	{
		switch(request.actionType())
		{
			case PLACE_TOTEM -> handleTotemRequest();
			case TAKE_CARD ->
			{
				String upper=request.upperRow()>0?request.upperRow()+" cards from the upper row":"";
				String lower=request.lowerRow()>0?request.lowerRow()+" cards from the lower row":"";

				System.out.println("ACTION REQUEST: Choose "+upper+" "+lower);

				Map<Integer, String> pickableUpper=new LinkedHashMap<>();
				Map<Integer, String> pickableLower=new LinkedHashMap<>();

				if(request.upperRow()>0)
				{
					for(int i=0; i<lastState.upperRow().size(); i++)
					{
						String id=lastState.upperRow().get(i);
						if(!getCardInfo(id).startsWith("EVENT"))
							pickableUpper.put(i+1, id);
					}
				}

				if(request.lowerRow()>0)
				{
					for(int i=0; i<lastState.lowerRow().size(); i++)
					{
						String id=lastState.lowerRow().get(i);
						if(!getCardInfo(id).startsWith("EVENT"))
							pickableLower.put(i+1, id);
					}
				}

				Set<String> response = pickCards(pickableUpper, pickableLower, request.upperRow(), request.lowerRow());

				try {
					controller.takeCard(response);
				} catch (RemoteException e) {
					System.err.println("[ERROR] Failed to send response: " + e.getMessage());
				}
			}
		}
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

	private void handleTotemRequest()
	{
		System.out.println("ACTION REQUEST: Place totem on a free path card.");

		List<OfferCardDTO> freeIDs=lastState.path().stream()
				.filter(p -> p.occupantID()==null)
				.toList();

		List<Character> validIDs=freeIDs.stream().map(OfferCardDTO::id).toList();

		System.out.println("Available path card");
		printPath(freeIDs);

		try {
			controller.placeTotem(readValidChar(validIDs));
		} catch (RemoteException e) {
			System.err.println("[ERROR] Failed to send response: " + e.getMessage());
		}
	}

	private char readValidChar(List<Character> valid)
	{
		while(true)
		{
			System.out.print(BOLD+"> "+RESET);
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
				System.out.println(RED+"Format: <u/l> <position> e.g. 'u 2'"+RESET);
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
				System.out.println(RED+"Invalid input format!"+RESET);
				continue;
			}

			if(row.equals("u"))
			{
				if(pickedUpper>=upperAmount) System.out.println(RED+"No more cards to pick from upper row."+RESET);
				else if(!upperPickable.containsKey(index)) System.out.println(RED+"Invalid upper position."+RESET);
				else
				{
					chosen.add(upperPickable.get(index));
					upperPickable.remove(index);
					pickedUpper++;
				}
			}
			else if(row.equals("l"))
			{
				if(pickedLower>=lowerAmount) System.out.println(RED+"No more cards to pick from lower row."+RESET);
				else if(!lowerPickable.containsKey(index)) System.out.println(RED+"Invalid lower position."+RESET);
				else
				{
					chosen.add(lowerPickable.get(index));
					lowerPickable.remove(index);
					pickedLower++;
				}
			}
			else
				System.out.println(RED+"Row must be 'u' or 'l'."+RESET);
		}

		return chosen;
	}

	@Override
	public String requirePlayerUsername(boolean retry) {
		if(retry)
			System.out.println(RED+"Username already taken!"+RESET);

		System.out.print(BOLD+"Enter your username: "+RESET);
		this.playerID = scanner.nextLine().trim();

		return playerID;
	}

	@Override
	public void send(Object response) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'send'");
	}
}

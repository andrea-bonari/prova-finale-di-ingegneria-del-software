package it.polimi.ingsw.View.TUI;

import it.polimi.ingsw.Client.ClientPlayer;
import it.polimi.ingsw.DTOs.*;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;

import java.util.HashMap;
import java.util.List;

public class Renderer
{
	private final HashMap<String, Card> cards;
	private final List<OfferCard> path;

	public Renderer(HashMap<String, Card> cards, List<OfferCard> path)
	{
		this.cards=cards;
		this.path=path;
	}

	public void renderGame(GameDTO state, ClientPlayer me)
	{
		clear();

		printHeader(state);

		System.out.println(ANSI.BOLD+"TURN ORDER CARD:"+ANSI.RESET);
		printTurnOrderCard(state);

		System.out.println(ANSI.BOLD+"UPPER ROW:"+ANSI.RESET);
		printRow(state.upperRow(), "U");
		System.out.println(ANSI.BOLD+"LOWER ROW:"+ANSI.RESET);
		printRow(state.lowerRow(), "L");

		System.out.println(ANSI.BOLD+"PATH:"+ANSI.RESET);
		printPath(state, state.path());

		System.out.print(ANSI.BOLD+"MY HAND: "+ANSI.RESET);
		printMyHand(me);

		System.out.println(ANSI.BOLD+"OTHERS PLAYER:"+ANSI.RESET);
		printOthersHand(state, me);
	}

	public void renderLobby(LobbyStatusDTO dto, ClientPlayer me)
	{
		clear();
		System.out.println(ANSI.BOLD+"Lobby: "+dto.lobbyName()+ANSI.RESET);
		System.out.println("Connected players: "+ANSI.CYAN+dto.playerNames().size()+"/"+dto.maxPlayers()+ANSI.RESET);

		for(String player:dto.playerNames()) {
			if(player.equals(me.getNickname())) System.out.println("\t>"+ANSI.GREEN+player+" (you)"+ANSI.RESET);
			else System.out.println("\t>"+ANSI.CYAN+player+ANSI.RESET);
		}

		System.out.println("\n"+ANSI.YELLOW+"Waiting for others player..."+ANSI.RESET);
	}

	private void printHeader(GameDTO state)
	{
		System.out.printf("%sROUND: %d/10 | ERA: %d | TURN: %s%s%n",
				ANSI.BOLD, state.round(), state.era(), state.players().getFirst().nickname(), ANSI.RESET);
	}

	public void printRow(List<String> row, String prefix)
	{
		for(int i=0; i<row.size(); i++)
		{
			Card card=cards.get(row.get(i));

			System.out.printf("%s\t%s%d) %s%s%s%n",
					ANSI.CYAN, prefix.toUpperCase(), i+1, colorCard(card), card.toString(), ANSI.RESET);
		}
	}

	public void printPath(GameDTO state, List<OfferCardDTO> p)
	{
		for(OfferCardDTO offerCardDTO : p)
		{
			if(offerCardDTO.id()=='0') continue;
			OfferCard oc=path.get(offerCardDTO.id()-'A');
			String occupant=offerCardDTO.occupantID()!=null
					?ANSI.RED+"[occupied by: "+nicknameOf(state, offerCardDTO.occupantID())+"]"+ANSI.RESET
					:"";

			System.out.printf("%s\t%c) %s %s%s%n",
					ANSI.CYAN, offerCardDTO.id(), occupant, oc.toString(), ANSI.RESET);
		}
	}

	private void printMyHand(ClientPlayer me)
	{
		System.out.printf("%sPRESTIGE: %d | FOOD: %d%s%n",
				ANSI.BOLD, me.getPrestigePoint(), me.getFood(), ANSI.RESET);

		List<String> cardsID=me.getTribe().getCards().stream().map(Card::getId).toList();

		printRow(cardsID, "");
	}

	private void printOthersHand(GameDTO state, ClientPlayer me)
	{
		for(PlayerDTO p: state.players())
		{
			if(p.nickname().equals(me.getNickname())) continue;

			System.out.printf("%sPLAYER: %s | PRESTIGE: %d | FOOD: %d%s%n",
					ANSI.BOLD, p.nickname(), p.prestige(), p.food(), ANSI.RESET);

			printRow(p.tribe(), "");

			System.out.println();
		}
	}

	private void printTurnOrderCard(GameDTO state)
	{
		TurnOrderCardDTO toc=state.turnOrderCard();
		if(toc==null) return;

		List<String> slots=toc.slots();
		List<Integer> bonuses=toc.bonus();

		for(int i=0; i<slots.size(); i++)
		{
			String occupantID=slots.get(i);
			int bonus=bonuses.get(i);
			boolean isLast=(i==slots.size()-1);

			String slotLabel=isLast
					?ANSI.RED+"[PENALTY]"+ANSI.RESET
					:bonus>0?ANSI.GREEN+"[+"+bonus+" food]"+ANSI.RESET:"";

			String occupantLabel=occupantID!=null
					?ANSI.YELLOW+nicknameOf(state, occupantID)+ANSI.RESET
					:ANSI.CYAN+"free"+ANSI.RESET;

			System.out.printf("%s\t%d) %s %s%s%n",
					ANSI.CYAN, i+1, slotLabel, occupantLabel, ANSI.RESET);
		}
	}

	public void showMessage(String msg)
	{
		System.out.println(ANSI.CYAN+msg+ANSI.RESET);
	}

	public void showError(String error)
	{
		System.out.println(ANSI.RED+error+ANSI.RESET);
	}

	//Helpers
	private String colorCard(Card card)
	{
		if(card.isBuilding()) return ANSI.GREEN;
		if(card.isEvent()) return ANSI.ORANGE;
		return ANSI.BLUE;
	}

	private String nicknameOf(GameDTO state, String id)
	{
		return state.players().stream()
				.filter(p -> p.id().equals(id))
				.map(PlayerDTO::nickname)
				.findFirst()
				.orElse("?");
	}

	public void clear()
	{
		System.out.println("\u001B[2J\u001B[H");
		System.out.flush();
	}
}
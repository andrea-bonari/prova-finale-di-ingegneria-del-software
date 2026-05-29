package it.polimi.ingsw.View.TUI;

import it.polimi.ingsw.Client.ClientPlayer;
import it.polimi.ingsw.DTOs.*;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles all console rendering for the TUI.<p>
 * this class has no knowledge of input or network; it only prints.
 * All methods are intentionally side-effect-free with respect state:
 * callers pass in what needs to be displayed.
 */
public class TUIRenderer
{
	private final HashMap<String, Card> cards;
	private final List<OfferCard> path;

	public TUIRenderer(HashMap<String, Card> cards, List<OfferCard> path)
	{
		this.cards=cards;
		this.path=path;
	}

	public void intro()
	{
		System.out.println("""
				                     ▄                                                   \s
				                     ██▄▄▄▄▄▄▄    ▄▄▄▄                             ▄▄▄▄  \s
				  ▄          ▐█▌     ██▀▀▀▀▀▀▀   ▄█████         ▄▄█████▄          ▄█████ \s
				  █▌         ██▌     ██         ▐██  ▀█▌      ▄██▀     ▀█▄       ▐██  ▀█▌\s
				  █▌        ▐██▌     ██         ██▌   █▌     ▄█▀         ██▄     ██▌   █▌\s
				  █▌        █ ██     ██▌        ███   ▀     ▄█▀           ███    ███   ▀ \s
				 ▐██       ▐█ ██     ██▌        ▐██▄       ▄█▀             ██▄   ▐██▄    \s
				 ▐██▌      █▌ ██     ██▌        ▐███      ▐█▀               ██   ▐███    \s
				 ██▌█     ▐█  ██▌    ██▌         ████     ▐█                ███   ████   \s
				 ██▌█     █▌  ██▌   ▐███         ▀████    █▌                ▀██   ▀████  \s
				 ██▌▐▌    █   ██▌   ▐███          ████▄   █▌                 ██    ████▄ \s
				 ██▌ █   ▐▌   ██▌   ▐███          ▀████   █▌                ▐██    ▀████ \s
				 ██▌ ▐▌  █    ███   ▐███           █████  █▌                ███     █████\s
				 ██▌  █ ▐█    ███▌  ▐███            ████  █▌                ███      ████\s
				▐██▌  █▄█     ███▌  ▐█████▄         █████ ▐█                ██       █████
				▐██▌  ▐██     ▐███  ▐███            ▀████  █▄              ██▀       ▀████
				▐██▌   ██     ▐███  ▐███             ████  ▐█▄            ███         ████
				▐██▌   █▀     ▐███  ▐███        ▄    ███▀   ▀█▄          ██▀     ▄    ███▀
				▐██▌           ███   ███       ▐█    ██▀     ▀██▄     ▄▄██▀     ▐█    ██▀\s
				▐██▌           ██▀   ███▄▄▄     ██▄▄██▀        ▀████████▀        ██▄▄██▀ \s
				 ▀             ▀     ▀████████▌  ▀▀▀▀                             ▀▀▀▀   \s""");
	}

	public void showGame(GameDTO state, ClientPlayer me)
	{
		clear();

		printHeader(state);

		System.out.println(ANSI.BOLD+"\nTURN ORDER CARD:"+ANSI.RESET);
		printTurnOrderCard(state);

		System.out.println(ANSI.BOLD+"\nUPPER ROW:"+ANSI.RESET);
		printRow(state.upperRow(), "U");
		System.out.println(ANSI.BOLD+"LOWER ROW:"+ANSI.RESET);
		printRow(state.lowerRow(), "L");

		System.out.println(ANSI.BOLD+"\nPATH:"+ANSI.RESET);
		printPath(state, state.path());

		System.out.print(ANSI.BOLD+"\nMY HAND: "+ANSI.RESET);
		printMyHand(me);

		System.out.println(ANSI.BOLD+"\nOTHERS PLAYER:"+ANSI.RESET);
		printOthersHand(state, me);
	}

	public void showLobby(LobbyStatusDTO.LobbyEntryDTO dto, ClientPlayer me)
	{
		clear();
		System.out.println(ANSI.BOLD+"Lobby: "+dto.lobbyName()+ANSI.RESET);
		System.out.println("Connected players: "+ANSI.CYAN+dto.playerNames().size()+"/"+dto.maxPlayers()+ANSI.RESET);

		for(String player:dto.playerNames()) {
			if(player.equals(me.getNickname())) 
				System.out.println("\t>"+ANSI.GREEN+player+" (you)"+ANSI.RESET);
			else 
				System.out.println("\t>"+ANSI.CYAN+player+ANSI.RESET);
		}

		System.out.println("\n"+ANSI.YELLOW+"Waiting for others player..."+ANSI.RESET);
	}

	private void showAvailableLobby(LobbyStatusDTO dto)
	{
		dto.entries().stream()
				.filter(entry -> entry.playerNames().size()!=entry.maxPlayers())
				.forEach(entry ->
						System.out.printf("- %s%s%s (%d/%d players)%n",
								ANSI.GREEN,
								entry.lobbyName(),
								ANSI.RESET,
								entry.playerNames().size(),
								entry.maxPlayers()));
	}

	public void showLeaderBoard(LeaderBoardDTO dto)
	{
		System.out.println("===================================================");
		System.out.println("                     LEADERBOARD                   ");
		System.out.println("===================================================");
		System.out.printf("%-5s | %-15s | %-10s | %-5s%n", "POS", "PLAYER", "PRESTIGE", "FOOD");
		System.out.println("---------------------------------------------------");

		for(LeaderBoardDTO.LeaderBoardEntryDTO entry: dto.entries())
		{
			System.out.printf("%s%-5d | %-15s | %-10d | %-5d%s%n",
					entry.position()==1?ANSI.YELLOW:"",
					entry.position(),
					entry.nickname(),
					entry.prestigePoints(),
					entry.food(),
					ANSI.RESET);
		}

		System.out.println("===================================================");
	}

	public void showMessage(String msg)
	{
		System.out.println(ANSI.CYAN+msg+ANSI.RESET);
	}

	public void showError(String error)
	{
		System.out.println(ANSI.RED+error+ANSI.RESET);
	}

	public void showUsernamePrompt(boolean retry)
	{
		clear();
		System.out.println(retry?ANSI.RED+"Username taken. "+ANSI.RESET+"Enter username: ":"Enter username: ");
	}

	public void showLobbySelectionMenu(LobbyStatusDTO dto)
	{
		clear();

		int numberOfNotStartedGame=(int)dto.entries().stream()
				.filter(l -> l.playerNames().size()!=l.maxPlayers())
				.count();

		System.out.print(ANSI.CYAN+"Games waiting for players: "+ANSI.RESET);

		if(numberOfNotStartedGame==0)
			System.out.println(ANSI.RED+"No game found."+ANSI.RESET);
		else
		{
			System.out.println(numberOfNotStartedGame);
			showAvailableLobby(dto);
		}
	}

	public void showPathCardsPrompt(List<OfferCardDTO> freePath, GameDTO state)
	{
		System.out.println("ACTION REQUEST: Place totem on a free path card.");
		System.out.println("Available path cards:");
		printPath(state, freePath);
	}

	public void showPickCardsPrompt(int upperAmount, int lowerAmount, Map<Integer, String> upperRow, Map<Integer, String> lowerRow)
	{
		String upper=upperAmount>0?upperAmount+" cards from the upper row":"";
		String lower=lowerAmount>0?lowerAmount+" cards from the lower row":"";
		System.out.println("ACTION REQUEST: Choose "+upper+" "+lower);
	}

	public void showPickRowPrompt(boolean canUpper, boolean canLower)
	{
		System.out.printf(ANSI.BOLD+"Pick from %s: "+ANSI.RESET,
			(canUpper && canLower)?"upper or lower":
			canUpper?"upper":"lower");
	}

	public void showPrompt()
	{
		System.out.print(ANSI.BOLD+"> "+ANSI.RESET);
	}
	
	public void showInvalidInput()
	{
		System.out.print(ANSI.RED+"Invalid input! "+ANSI.RESET+"Try again\n"+ANSI.BOLD+"> "+ANSI.RESET);
	}

	public void showEndGamePrompt()
	{
		System.out.println("\n"+ANSI.YELLOW+ANSI.BOLD+"=========================================================="+ANSI.RESET);
		System.out.println(ANSI.BOLD+">> Press ENTER to return to the lobby selection menu... <<"+ANSI.RESET);
		System.out.println(ANSI.YELLOW+ANSI.BOLD+"=========================================================="+ANSI.RESET);

	}
	
	//PRINT HELPERS
	private void printHeader(GameDTO state)
	{
		System.out.printf("%sROUND: %d/10 | ERA: %d | TURN: %s%s%n",
			ANSI.BOLD, state.round(), state.era(), state.players().getFirst().nickname(), ANSI.RESET);
	}

	private void printRow(List<String> row, String prefix)
	{
		for(int i=0; i<row.size(); i++)
		{
			Card card=cards.get(row.get(i));

			System.out.printf("%s\t%s%d) %s%s%s%n",
					ANSI.CYAN, prefix.toUpperCase(), i+1, colorCard(card), card.toString(), ANSI.RESET);
		}
	}

	private void printPath(GameDTO state, List<OfferCardDTO> p)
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

	private void printPickable(Map<Integer, String> pickable, String prefix)
	{
		pickable.forEach((pos, id) -> {
			Card card=cards.get(id);
			System.out.printf("%s\t%s%d) %s%s%s%n",
				ANSI.CYAN, prefix.toUpperCase(), pos, colorCard(card), card.toString(), ANSI.RESET);
		});
	}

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

	private void clear()
	{
		System.out.println("\u001B[2J\u001B[H");
		System.out.flush();
	}

    public void showGlobalLeaderBoard(DatabaseDTO dto, ClientPlayer me) {
        System.out.println("===================================================");
        System.out.println("                     LEADERBOARD                   ");
        System.out.println("===================================================");
        System.out.printf("%-5s | %-15s | %-10s %n", "POS", "PLAYER", "PRESTIGE");
        System.out.println("---------------------------------------------------");

        for(DatabaseDTO.DatabaseEntryDTO entry: dto.entries())
        {
            System.out.printf("%s%-5d | %-15s | %-10d %s%n",
                    entry.nickname().equals(me.getNickname()) ? ANSI.BOLD : "",
                    entry.position(),
                    entry.nickname(),
                    entry.prestige(),
                    ANSI.RESET);
        }

        System.out.println("===================================================");
    }
}
package it.polimi.ingsw.View.TUI;

import it.polimi.ingsw.DTOs.ActionRequestDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyDTO;
import it.polimi.ingsw.DTOs.LobbyPlayerDTO;
import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.DTOs.PlayerDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Utils.CardLoader;

import java.util.List;

/**
 * Responsible for rendering the text-based game UI to the console.
 * <p>
 * Provides convenience printing methods (info, error, prompts) and
 * higher-level render helpers for lobby, game state, action requests and
 * end-of-game display.
 */
public class Screen {
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String CYAN = "\u001B[36m";
    private static final String YELLOW = "\u001B[33m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String ORANGE = "\u001B[38;5;208m";
    private static final String BLUE = "\u001B[34m";

    private final List<Card> cards = loadTribeCards();
    private final List<OfferCard> path = loadPathCards();

    public void clear() {
        System.out.print("\u001B[2J\u001B[H");
        System.out.flush();
    }

    public void println(String line) {
        System.out.println(line);
    }

    public void printPrompt(String text) {
        System.out.print(BOLD + text + RESET);
    }

    public void printError(String text) {
        println(RED + text + RESET);
    }

    public void printInfo(String text) {
        println(CYAN + text + RESET);
    }

    public void printLobby(LobbyDTO lobby, String myID) {
        clear();
        println(BOLD + "LOBBY" + RESET);
        println(String.format("Players: %d/%d (min %d)",
                lobby.players().size(), lobby.maxPlayers(), lobby.minPlayers()));

        for (LobbyPlayerDTO p : lobby.players()) {
            String status = p.ready() ? GREEN + "READY" + RESET : RED + "NOT READY" + RESET;
            println(String.format("- %s [%s]", p.nickname(), status));
        }

        if (myID == null) {
            return;
        }

        boolean meReady = lobby.players().stream()
                .filter(p -> p.nickname().equals(myID))
                .map(LobbyPlayerDTO::ready)
                .findFirst()
                .orElse(false);

        String readyCmd = meReady ? "unready" : "ready";
        String startCmd = lobby.canStart() ? "start" : "";

        System.out.print(BOLD + "Press R to toggle ready" + RESET + " or ");
        System.out.print(BOLD + "type '" + readyCmd + "'" + RESET);
        if (!startCmd.isEmpty()) {
            System.out.print(BOLD + " or 'start'" + RESET);
        }
        println("");
    }

    public void printGame(GameDTO game, String myID) {
        if (game == null) {
            printInfo("Waiting for game state...");
            return;
        }

        PlayerDTO me = game.players().stream()
                .filter(p -> p.id().equals(myID))
                .findFirst()
                .orElse(null);

        println(YELLOW + "GAME UPDATED" + RESET);
        printHeader(game);

        println(BOLD + "UPPER ROW:" + RESET);
        printRow(game.upperRow(), "U");
        println(BOLD + "LOWER ROW:" + RESET);
        printRow(game.lowerRow(), "L");

        println(BOLD + "PATH:" + RESET);
        printPath(game, game.path());

        System.out.print(BOLD + "MY HAND: " + RESET);
        if (me != null) {
            printMyHand(me);
        } else {
            println(" " + RED + "(not in game yet)" + RESET);
        }

        System.out.print(BOLD + "OTHERS PLAYER: \n" + RESET);
        printOthersHand(game);
    }

    public void printTotemRequest(List<OfferCardDTO> freePaths) {
        println("ACTION REQUEST: Place totem on a free path card.");
        println("Available path cards:");
        printPath(null, freePaths);
    }

    public void printTakeCardRequest(ActionRequestDTO request) {
        String upper = request.upperRow() > 0 ? request.upperRow() + " cards from the upper row" : "";
        String lower = request.lowerRow() > 0 ? request.lowerRow() + " cards from the lower row" : "";
        println("ACTION REQUEST: Choose " + upper + " " + lower);
        println("Format: <u/l> <position> e.g. 'u 2'");
    }

    public void printEnd(GameDTO finalState, String myID) {
        clear();
        println(BOLD + "GAME OVER" + RESET);
        printGame(finalState, myID);
    }

    private void printHeader(GameDTO game) {
        println(String.format("%sROUND: %d/10 | ERA: %d | TURN: %s%s",
                BOLD, game.round(), game.era(), game.players().getFirst().nickname(), RESET));
    }

    private void printRow(List<String> row, String prefix) {
        for (int i = 0; i < row.size(); i++) {
            String cardInfo = getCardInfo(row.get(i));
            println(String.format("%s\t%s%d) %s%s%s",
                    CYAN, prefix.toUpperCase(), i + 1, colorCard(cardInfo), cardInfo, RESET));
        }
    }

    private void printPath(GameDTO game, List<OfferCardDTO> p) {
        for (OfferCardDTO offerCardDTO : p) {
            OfferCard oc = path.get(Character.toLowerCase(offerCardDTO.id()) - 'a');
            String occupant = offerCardDTO.occupantID() != null && game != null
                    ? RED + "[occupied by: " + nicknameOf(game, offerCardDTO.occupantID()) + "]" + RESET
                    : "";

            println(String.format("%s\t%c) %s %s%s",
                    CYAN, offerCardDTO.id(), occupant, oc.toString(), RESET));
        }
    }

    private void printMyHand(PlayerDTO me) {
        println(String.format("%sPRESTIGE: %d | FOOD: %d%s",
                BOLD, me.prestige(), me.food(), RESET));
        printRow(me.tribe(), "");
    }

    private void printOthersHand(GameDTO game) {
        for (PlayerDTO p : game.players()) {
            println(String.format("%sPLAYER:%s | PRESTIGE: %d | FOOD: %d%s",
                    BOLD, p.nickname(), p.prestige(), p.food(), RESET));

            printRow(p.tribe(), "");
            println("");
        }
    }

    private String getCardInfo(String cardID) {
        return cards.stream()
                .filter(c -> c.getId().equals(cardID))
                .map(Card::toString)
                .findFirst()
                .orElse("");
    }

    private String colorCard(String card) {
        if (card.startsWith("BUILDING,")) {
            return GREEN;
        }
        if (card.startsWith("EVENT")) {
            return ORANGE;
        }
        return BLUE;
    }

    private String nicknameOf(GameDTO game, String id) {
        return game.players().stream()
                .filter(p -> p.id().equals(id))
                .map(PlayerDTO::nickname)
                .findFirst()
                .orElse("?");
    }

    private static List<Card> loadTribeCards() {
        try {
            return CardLoader.loadTribeCard();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load tribe cards", e);
        }
    }

    private static List<OfferCard> loadPathCards() {
        try {
            return CardLoader.loadPath();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load path cards", e);
        }
    }
}

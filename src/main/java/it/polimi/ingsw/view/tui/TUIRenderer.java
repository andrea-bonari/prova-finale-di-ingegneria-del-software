package it.polimi.ingsw.view.tui;

import it.polimi.ingsw.dtos.*;
import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.model.cards.OfferCard;
import it.polimi.ingsw.model.Player;

import java.util.HashMap;
import java.util.List;

/**
 * Handles all console rendering for the TUI.<p>
 * this class has no knowledge of input or network; it only prints.
 * All methods are intentionally side-effect-free with respect state:
 * callers pass in what needs to be displayed.
 */
public class TUIRenderer {
    private final HashMap<String, Card> cards;
    private final List<OfferCard> path;

    /**
     * Constructs a new TUIRenderer with the provided card catalogues.
     *
     * @param cards full card catalogue (for name/type lookup)
     * @param path  full offerCard catalogue (for offer rendering)
     */
    public TUIRenderer(HashMap<String, Card> cards, List<OfferCard> path) {
        this.cards = cards;
        this.path = path;
    }

    /**
     * Renders the big stylized ASCII art title sequence intro banner on screen startup.
     */
    public void intro() {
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

        System.out.println(ANSI.ITALIC + "© Cranio Creations" + ANSI.RESET + "\n");
        System.out.println("Press ENTER to continue");
    }

    /**
     * Completely clears the console viewport screen and draws the entire updated game board view.
     * Displays the header info, Turn Order card slots, offer tracks, action path, local user stats, and foreign hands.
     *
     * @param state the unified data transfer object containing the current state profile of the match
     * @param me    the local client's instance model containing private wallet trackers
     */
    public void showGame(GameDTO state, Player me) {
        clear();

        printHeader(state);

        System.out.println(ANSI.BOLD + "\nTURN ORDER CARD:" + ANSI.RESET);
        printTurnOrderCard(state);

        System.out.println(ANSI.BOLD + "\nUPPER ROW:" + ANSI.RESET);
        printRow(state.upperRow(), "U");
        System.out.println(ANSI.BOLD + "LOWER ROW:" + ANSI.RESET);
        printRow(state.lowerRow(), "L");

        System.out.println(ANSI.BOLD + "\nPATH:" + ANSI.RESET);
        printPath(state, state.path());

        System.out.print(ANSI.BOLD + "\nMY HAND: " + ANSI.RESET);
        printMyHand(me);

        System.out.println(ANSI.BOLD + "\nOTHER PLAYERS:" + ANSI.RESET);
        printOtherHands(state, me);
    }

    /**
     * Renders a specialized screen interface displaying lobby population details and readiness statuses.
     *
     * @param dto the tracking information detailing player rosters inside the active staging room
     * @param me  the local user reference used to distinctively color-code their own name tag entry
     */
    public void showLobby(LobbyStatusDTO.LobbyEntryDTO dto, Player me) {
        clear();
        System.out.println(ANSI.BOLD + "Lobby: " + dto.lobbyName() + ANSI.RESET);
        System.out.println("Connected players: " + ANSI.CYAN + dto.playerNames().size() + "/" + dto.maxPlayers() + ANSI.RESET);

        for (String player : dto.playerNames()) {
            if (player.equals(me.getNickname()))
                System.out.println(">" + ANSI.GREEN + player + " (you)" + ANSI.RESET);
            else
                System.out.println(">" + ANSI.CYAN + player + ANSI.RESET);
        }

        System.out.println("\n" + ANSI.YELLOW + "Waiting for other players..." + ANSI.RESET);
    }

    /**
     * Displays available unfulfilled game lobbies on screen.
     *
     * @param dto the DTO containing the active game lobbies
     */
    private void showAvailableLobby(LobbyStatusDTO dto) {
        dto.entries().stream()
                .filter(entry -> entry.playerNames().size() != entry.maxPlayers())
                .forEach(entry ->
                        System.out.printf("- %s%s%s (%d/%d players)%n",
                                ANSI.GREEN,
                                entry.lobbyName(),
                                ANSI.RESET,
                                entry.playerNames().size(),
                                entry.maxPlayers()));
    }

    /**
     * Prints a formatted local match leaderboard box display showing the relative performance statistics.
     * Highlight indicators tag the current leading placement position.
     *
     * @param dto the DTO containing the presenting end-of-game position rows
     */
    public void showLeaderBoard(LeaderBoardDTO dto) {
        System.out.println("=========================================================");
        System.out.println("                     LEADERBOARD                   ");
        System.out.println("=========================================================");
        System.out.printf("%-5s | %-20s | %-10s | %-5s%n", "POS", "PLAYER", "PRESTIGE", "FOOD");
        System.out.println("---------------------------------------------------------");

        for (LeaderBoardDTO.LeaderBoardEntryDTO entry : dto.entries()) {
            System.out.printf("%s%-5d | %-20s | %-10d | %-5d%s%n",
                    entry.position() == 1 ? ANSI.YELLOW : "",
                    entry.position(),
                    entry.nickname(),
                    entry.prestigePoints(),
                    entry.food(),
                    ANSI.RESET);
        }

        System.out.println("=========================================================");
    }

    /**
     * Renders a global cross-game matchmaking persistence database leaderboard table.
     * Highlights the row corresponding to the local querying client.
     *
     * @param dto the DTO containing global scores across the whole system architecture
     * @param me  the local player context used to tag individual personal achievement rows
     */
    public void showGlobalLeaderBoard(DatabaseDTO dto, Player me) {
        System.out.println("=========================================================");
        System.out.println("                   GLOBAL LEADERBOARD                    ");
        System.out.println("=========================================================");
        System.out.printf("%-5s | %-20s | %-10s %n", "POS", "PLAYER", "PRESTIGE");
        System.out.println("---------------------------------------------------------");

        for (DatabaseDTO.DatabaseEntryDTO entry : dto.entries()) {
            System.out.printf("%s%-5d | %-20s | %-10d %s%n",
                    entry.nickname().equals(me.getNickname()) ? ANSI.BOLD : "",
                    entry.position(),
                    entry.nickname(),
                    entry.prestige(),
                    ANSI.RESET);
        }

        System.out.println("=========================================================");
    }

    /**
     * Prints a standard system alert info banner highlighted in cyan coloration.
     *
     * @param msg the message text to report
     */
    public void showMessage(String msg) {
        System.out.println(ANSI.CYAN + msg + ANSI.RESET);
    }

    /**
     * Prints an error notification string formatted in red text.
     *
     * @param error the descriptive message defining the error
     */
    public void showError(String error) {
        System.out.println(ANSI.RED + error + ANSI.RESET);
    }

    /**
     * Renders the primary navigation terminal landing menu used to select unstarted match sessions.
     * Reports warnings if no vacant matches are discovered.
     *
     * @param dto the DTO containing the status container describing available rooms
     */
    public void showLobbySelectionMenu(LobbyStatusDTO dto) {
        clear();

        int numberOfNotStartedGame = (int) dto.entries().stream()
                .filter(l -> l.playerNames().size() != l.maxPlayers())
                .count();

        System.out.print(ANSI.CYAN + "Games waiting for players: " + ANSI.RESET);

        if (numberOfNotStartedGame == 0)
            System.out.println(ANSI.RED + "No game found." + ANSI.RESET);
        else {
            System.out.println(numberOfNotStartedGame);
            showAvailableLobby(dto);
        }
    }

    /**
     * Generates an active user command-line action interface for totem placements.
     * Filters down and lists only vacant valid paths.
     *
     * @param freePath a filtered {@link List} detailing open path card available for legal selection
     * @param state    the game snapshot
     */
    public void showPathCardsPrompt(List<OfferCardDTO> freePath, GameDTO state) {
        System.out.println("ACTION REQUEST: Place totem on a free path card.");
        System.out.println("Available path cards:");
        printPath(state, freePath);
    }

    /**
     * Generates a prompt detailing how many items a player is forced to select.
     *
     * @param upperAmount explicit quantity total to resolve out of the upper row
     * @param lowerAmount explicit quantity total to resolve out of the lower row
     */
    public void showPickCardsPrompt(int upperAmount, int lowerAmount) {
        String upper = upperAmount > 0 ? upperAmount + " cards from the upper row" : "";
        String lower = lowerAmount > 0 ? lowerAmount + " cards from the lower row" : "";
        System.out.println("ACTION REQUEST: Choose " + upper + " " + lower);
    }

    /**
     * Displays a contextual pick selection query based on which of the card rows are legally accessible.
     *
     * @param canUpper flag indicating if upper row card are legally accessible
     * @param canLower flag indicating if lower row card are legally accessible
     */
    public void showPickRowPrompt(boolean canUpper, boolean canLower) {
        System.out.printf(ANSI.BOLD + "Pick from %s: " + ANSI.RESET,
                (canUpper && canLower) ? "upper or lower" :
                        canUpper ? "upper" : "lower");
    }

    /**
     * Prints out the basic interactive command-line shell caret indicator symbol.
     */
    public void showPrompt() {
        System.out.print(ANSI.BOLD + "> " + ANSI.RESET);
    }

    /**
     * Warns the player about malformed entries, loop printing instructions to encourage a retry.
     */
    public void showInvalidInput() {
        System.out.print(ANSI.RED + "Invalid input! " + ANSI.RESET + "Try again\n" + ANSI.BOLD + "> " + ANSI.RESET);
    }

    /**
     * Displays a stylized closing status prompt window signaling match completion.
     */
    public void showEndGamePrompt() {
        System.out.println("\n" + ANSI.YELLOW + ANSI.BOLD + "==========================================================" + ANSI.RESET);
        System.out.println(ANSI.BOLD + ">> Press ENTER to return to the lobby selection menu... <<" + ANSI.RESET);
        System.out.println(ANSI.YELLOW + ANSI.BOLD + "==========================================================" + ANSI.RESET);
    }

    //PRINT HELPERS

    /**
     * Outputs game round status banners summarizing game information.
     *
     * @param state active game snapshot
     */
    private void printHeader(GameDTO state) {
        System.out.printf("%sROUND: %d/10 | ERA: %d | TURN: %s%s%n",
                ANSI.BOLD, state.round(), state.era(), state.players().getFirst().nickname(), ANSI.RESET);
    }

    /**
     * Helper parsing utility sweeping individual row tracking sets to output colored text summaries.
     *
     * @param row    the {@link List} list holding active text ids
     * @param prefix letter tags applied to distinguish positions uniquely (e.g. 'U' or 'L')
     */
    private void printRow(List<String> row, String prefix) {
        for (int i = 0; i < row.size(); i++) {
            Card card = cards.get(row.get(i));

            System.out.printf("%s\t%s%d) %s%s%s%n",
                    ANSI.CYAN,
                    prefix.toUpperCase(),
                    i + 1,
                    colorCard(card),
                    card.toString(),
                    ANSI.RESET);
        }
    }

    /**
     * Displays path on screen, displaying names of player totems that occupy spaces.
     *
     * @param state active game snapshot
     * @param p     the catalogue of path action
     */
    private void printPath(GameDTO state, List<OfferCardDTO> p) {
        for (OfferCardDTO offerCardDTO : p) {
            if (offerCardDTO.id() == '0') continue;
            OfferCard oc = path.get(offerCardDTO.id() - 'A');
            String occupant = offerCardDTO.occupantID() != null
                    ? ANSI.RED + "[occupied by: " + nicknameOf(state, offerCardDTO.occupantID()) + "]" + ANSI.RESET
                    : "";

            System.out.printf("%s\t%c) %s %s%s%n",
                    ANSI.CYAN, offerCardDTO.id(), occupant, oc.toString(), ANSI.RESET);
        }
    }

    /**
     * Summarizes local user information and lists the cards inside their current tribe.
     *
     * @param me the local player context
     */
    private void printMyHand(Player me) {
        System.out.printf("%sPRESTIGE: %d | FOOD: %d%s%n",
                ANSI.BOLD, me.getPrestigePoint(), me.getFood(), ANSI.RESET);

        List<String> cardsID = me.getTribe().getCards().stream().map(Card::getId).toList();

        printRow(cardsID, "");
    }

    /**
     * Iterates over opponent profiles to draw info and card list.
     *
     * @param state active game snapshot
     * @param me    local user identity context used to skip redundant self-printing
     */
    private void printOtherHands(GameDTO state, Player me) {
        for (PlayerDTO p : state.players()) {
            if (p.nickname().equals(me.getNickname())) continue;

            System.out.printf("%sPLAYER: %s | PRESTIGE: %d | FOOD: %d%s%n",
                    ANSI.BOLD, p.nickname(), p.prestige(), p.food(), ANSI.RESET);

            printRow(p.tribe(), "");

            System.out.println();
        }
    }

    /**
     * Draws information summarizing turn order card, indexing bonuses along with penalties.
     *
     * @param state active game snapshot
     */
    private void printTurnOrderCard(GameDTO state) {
        TurnOrderCardDTO toc = state.turnOrderCard();
        if (toc == null) return;

        List<String> slots = toc.slots();
        List<Integer> bonuses = toc.bonus();

        for (int i = 0; i < slots.size(); i++) {
            String occupantID = slots.get(i);
            int bonus = bonuses.get(i);
            boolean isLast = (i == slots.size() - 1);

            String slotLabel = isLast
                    ? ANSI.RED + "[PENALTY]" + ANSI.RESET
                    : bonus > 0 ? ANSI.GREEN + "[+" + bonus + " food]" + ANSI.RESET : "";

            String occupantLabel = occupantID != null
                    ? ANSI.YELLOW + nicknameOf(state, occupantID) + ANSI.RESET
                    : ANSI.CYAN + "free" + ANSI.RESET;

            System.out.printf("%s\t%d) %s %s%s%n",
                    ANSI.CYAN, i + 1, slotLabel, occupantLabel, ANSI.RESET);
        }
    }

    /**
     * Color selection router providing distinct formatting wrappers matched to abstract card type variants.
     *
     * @param card the card object instance targeted for style coloring evaluation
     * @return an escape sequence token string defining green for Buildings, orange for Events, and blue for Characters
     */
    private String colorCard(Card card) {
        if (card.isBuilding()) return ANSI.GREEN;
        if (card.isEvent()) return ANSI.ORANGE;
        return ANSI.BLUE;
    }

    /**
     * Identity resolver translating internal identification codes into printable nicknames.
     *
     * @param state active game snapshot
     * @param id    the alphanumeric tag tracking a specific player
     * @return human-readable string nickname, or a fallback question mark placeholder
     */
    private String nicknameOf(GameDTO state, String id) {
        return state.players().stream()
                .filter(p -> p.id().equals(id))
                .map(PlayerDTO::nickname)
                .findFirst()
                .orElse("?");
    }

    /**
     * Clears the console viewport by sending ANSI escape sequences to reset the terminal display.
     */
    private void clear() {
        System.out.println("\u001B[2J\u001B[H");
        System.out.flush();
    }
}
package it.polimi.ingsw.view;

import it.polimi.ingsw.client.ClientController;
import it.polimi.ingsw.dtos.DatabaseDTO;
import it.polimi.ingsw.dtos.GameDTO;
import it.polimi.ingsw.dtos.LeaderBoardDTO;
import it.polimi.ingsw.dtos.LobbyStatusDTO;
import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.model.cards.OfferCard;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Session;
import it.polimi.ingsw.view.tui.InputHandler;
import it.polimi.ingsw.view.tui.TUIRenderer;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Orchestrator for the text-based user interface.<p>
 * This class is intentionally thin: it wires together {@link TUIRenderer} and
 * {@link InputHandler}, holds the shared mutable state (last game snapshot and the local player
 * reference), and implements {@link ViewInterface} by delegating to the two collaborators.<p>
 * All blocking user input is executed on a single-thread {@link ExecutorService} to avoid concurred input conflicts.
 */
public class TUIView implements ViewInterface {
    //Shared state
    private LobbyStatusDTO lastLobbyState;
    private GameDTO lastState;
    private Player me;

    //Collaborators
    private TUIRenderer renderer;
    private InputHandler input;
    private ClientController controller;

    //Cards catalogues
    private HashMap<String, Card> cards;

    /**
     * Single-thread executor for all blocking input tasks.
     */
    private final ExecutorService inputExecutor = Executors.newSingleThreadExecutor();

    /**
     * Constructs a new instance of the TUI view, initializing the input executor and preparing the view for dependency injection.
     *
     * @throws IOException if an I/O error occurs during initialization
     */
    public TUIView() throws IOException {
    }

    /**
     * Provides the runtime dependencies required by the TUI after initialization.
     *
     * @param cards      full card catalogue (for name/type lookup)
     * @param path       full offerCard catalogue (for offer rendering)
     * @param controller reference to the client controller for sending user actions
     */
    @Override
    public void setDependencies(HashMap<String, Card> cards, List<OfferCard> path, ClientController controller) {
        Scanner scanner = new Scanner(System.in);

        this.cards = cards;
        this.renderer = new TUIRenderer(cards, path);
        this.input = new InputHandler(scanner, this.renderer);
        this.controller = controller;
    }

    /**
     * Display the introductory screen of the application.
     */
    @Override
    public void intro() {
        renderer.intro();
        input.readReturn();
    }

    /**
     * Sets the local player instance associated with the view.
     *
     * @param me the local player
     */
    @Override
    public void setPlayer(Player me) {
        this.me = me;
        if (input != null) input.setDependencies(me, cards);
    }

    /**
     * Updates the view with the latest game state snapshot.
     *
     * @param state the data transfer object containing the complete game state
     */
    @Override
    public synchronized void update(GameDTO state) {
        lastState = state;
        renderer.showGame(state, me);
    }

    /**
     * Update the lobby UI with the latest lobby entry state
     *
     * @param dto the lobby entry to display
     */
    @Override
    public synchronized void updateLobbyStatus(LobbyStatusDTO.LobbyEntryDTO dto) {
        renderer.showLobby(dto, me);
    }

    /**
     * Display an informational message to the user.
     *
     * @param msg the message to be shown to the user
     */
    @Override
    public void showMessage(String msg) {
        renderer.showMessage(msg);
    }

    /**
     * Display an error message to the user.
     *
     * @param error the error message to be shown
     */
    @Override
    public void showError(String error) {
        renderer.showError(error);
    }

    /**
     * Display the final match leaderboard.
     *
     * @param winners leaderboard data containing the final ranking
     */
    @Override
    public void showLeaderBoard(LeaderBoardDTO winners) {
        renderer.showLeaderBoard(winners);
    }

    /**
     * Prompt the user to enter a username and sends it tu the server.
     *
     * @param session    active network session
     * @param controller client controller managing local state
     * @param retry      {@code true} if the previous attempt was rejected (e.g., due to a duplicate username)
     */
    @Override
    public void askPlayerUsername(Session session, ClientController controller, boolean retry) {
        inputExecutor.submit(() -> {
            try {
                System.out.println("Enter username: ");
                String username = input.readNonBlankLine("Username cannot be empty!");
                controller.setPendingUsername(username);
                session.setUsername(username);
            } catch (Exception e) {
                renderer.showError("Failed to send username: " + e.getMessage());
            }
        });
    }

    /**
     * Shows the lobby selection menu and handles user input.
     *
     * @param session active network session
     * @param dto     current lobby status snapshot
     */
    @Override
    public void askLobbySelection(Session session, LobbyStatusDTO dto) {
        this.lastLobbyState = dto;

        inputExecutor.submit(() -> {
            try {
                renderer.showLobbySelectionMenu(lastLobbyState);

                System.out.println("""
                        
                        1) Create a new game\
                        
                        2) Join an existing lobby\
                        
                        3) Refresh list\
                        
                        4) Exit game""");
                char choice = input.readValidChar(List.of('1', '2', '3', '4'));

                if (choice == '3') {
                    session.requestLobbyList();
                    return;
                }

                if (choice == '4') {
                    inputExecutor.shutdownNow();
                    System.out.println("Exiting game... Goodbye!");
                    System.exit(0);
                    return;
                }

                int numberOfNotStartedGame = (int) dto.entries().stream()
                        .filter(l -> l.playerNames().size() != l.maxPlayers())
                        .count();

                if (choice == '2' && numberOfNotStartedGame == 0) {
                    renderer.showError("No available lobby. Create a new one.");
                    session.requestLobbyList();
                    return;
                }

                System.out.println("Enter lobby ID");
                String lobbyID = input.readNonBlankLine("Lobby ID cannot be empty!");

                int maxPlayers = 0;
                if (choice == '1') {
                    System.out.println("How many players (2-5):");
                    maxPlayers = Character.getNumericValue(input.readValidChar(List.of('2', '3', '4', '5')));
                }

                session.setLobby(lobbyID, maxPlayers);
            } catch (Exception e) {
                renderer.showError("Impossible to connect to the lobby: " + e.getMessage());
            }
        });
    }

    /**
     * Request the user to place theis totem on a path card.
     *
     * @param session active network session
     */
    @Override
    public void askPlaceTotem(Session session) {
        inputExecutor.submit(() -> {
            try {
                char choice = input.readTotemPlacement(lastState);

                if (!controller.isMyTurn()) {
                    renderer.showMessage("Your turn is suspended because you're the last player in game.");
                    controller.clearPendingAction();
                    return;
                }

                session.placeTotem(choice);
            } catch (Exception e) {
                renderer.showError("Failed to send action: " + e.getMessage());
            }
        });
    }

    /**
     * Handles the card selection phase for the user.
     *
     * @param session     active network session
     * @param cardsAmount number of cards the player is allowed to pick
     */
    @Override
    public void askPickCards(Session session, int[] cardsAmount) {
        inputExecutor.submit(() -> {
            while (true) {
                if (!controller.isMyTurn()) {
                    controller.clearPendingAction();
                    return;
                }

                try {
                    List<String> selected = input.readCardPicks(lastState, cardsAmount);

                    if (!controller.isMyTurn()) {
                        renderer.showMessage("Your turn is suspended because you're the last player in game.");
                        controller.clearPendingAction();
                        return;
                    }

                    session.takeCard(selected);
                    return;

                } catch (Exception e) {
                    renderer.showError("Failed to send action: " + e.getMessage());
                    break;
                }
            }
        });
    }

    /**
     * Display the global leaderboard retrieved from the database.
     *
     * @param dto global leaderboard data
     */
    @Override
    public void showGlobalLeaderBoard(DatabaseDTO dto) {
        renderer.showGlobalLeaderBoard(dto, me);
    }

    /**
     * Prompts the user after game end handles return-to-lobby flow.
     *
     * @param session active network session
     */
    @Override
    public void askReturnToLobby(Session session) {
        inputExecutor.submit(() -> {
            try {
                renderer.showEndGamePrompt();
                input.readReturn();

                session.requestLobbyList();
            } catch (Exception e) {
                renderer.showError("Failed to request lobby list: " + e.getMessage());
            }
        });
    }
}
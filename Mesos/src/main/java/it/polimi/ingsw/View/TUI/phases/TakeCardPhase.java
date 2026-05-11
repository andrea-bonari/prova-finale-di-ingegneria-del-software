package it.polimi.ingsw.View.TUI.phases;

import it.polimi.ingsw.DTOs.ActionRequestDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Utils.CardLoader;
import it.polimi.ingsw.View.TUI.Phase;
import it.polimi.ingsw.View.TUI.Screen;
import it.polimi.ingsw.View.TUI.TuiEvent;

import java.rmi.RemoteException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * TUI phase that handles a "take card" action request.
 * <p>
 * Renders the game state and prompts the user to pick the requested
 * number of cards from the upper and/or lower rows. Tracks partial
 * selections and sends the choice to the server via the {@code Session}.
 */
public class TakeCardPhase implements Phase {
    private final String myID;
    private final List<Card> cards = loadTribeCards();

    private GameDTO state;
    private ActionRequestDTO request;
    private Map<Integer, String> upperPickable = new HashMap<>();
    private Map<Integer, String> lowerPickable = new HashMap<>();
    private int pickedUpper = 0;
    private int pickedLower = 0;
    private final Set<String> chosen = new HashSet<>();

    public TakeCardPhase(String myID, GameDTO state, ActionRequestDTO request) {
        this.myID = myID;
        this.state = state;
        this.request = request;
        rebuildPickables();
    }

    @Override
    public void onEnter(Screen screen) {
        render(screen);
    }

    @Override
    public Phase handle(TuiEvent event, Session session, Screen screen) {
        return switch (event) {
            case TuiEvent.ServerGameUpdate e -> {
                state = e.game();
                rebuildPickables();
                render(screen);
                yield this;
            }
            case TuiEvent.ServerActionRequest e -> {
                request = e.req();
                if (request.actionType() == ActionRequestDTO.Type.PLACE_TOTEM) {
                    yield new TotemPhase(myID, state, request);
                }
                rebuildPickables();
                render(screen);
                yield this;
            }
            case TuiEvent.ServerGameEnd e -> new EndPhase(myID, e.finalState());
            case TuiEvent.ServerMessage e -> {
                screen.printInfo(e.message());
                yield this;
            }
            case TuiEvent.ServerError e -> {
                screen.printError(e.message());
                yield this;
            }
            case TuiEvent.UserInput input -> {
                if (request == null || state == null) {
                    screen.printError("No active take-card request.");
                    yield this;
                }

                String[] parts = input.line().trim().toLowerCase().split(" ");
                if (parts.length != 2) {
                    screen.printError("Format: <u/l> <position> e.g. 'u 2'");
                    screen.printPrompt(promptText());
                    yield this;
                }

                String row = parts[0];
                int index;
                try {
                    index = Integer.parseInt(parts[1]);
                } catch (NumberFormatException ex) {
                    screen.printError("Invalid input format!");
                    screen.printPrompt(promptText());
                    yield this;
                }

                if (row.equals("u")) {
                    if (pickedUpper >= request.upperRow()) {
                        screen.printError("No more cards to pick from upper row.");
                    } else if (!upperPickable.containsKey(index)) {
                        screen.printError("Invalid upper position.");
                    } else {
                        chosen.add(upperPickable.remove(index));
                        pickedUpper++;
                    }
                } else if (row.equals("l")) {
                    if (pickedLower >= request.lowerRow()) {
                        screen.printError("No more cards to pick from lower row.");
                    } else if (!lowerPickable.containsKey(index)) {
                        screen.printError("Invalid lower position.");
                    } else {
                        chosen.add(lowerPickable.remove(index));
                        pickedLower++;
                    }
                } else {
                    screen.printError("Row must be 'u' or 'l'.");
                }

                if (pickedUpper == request.upperRow() && pickedLower == request.lowerRow()) {
                    if (session == null) {
                        screen.printError("Not connected yet.");
                        yield this;
                    }
                    try {
                        session.takeCard(chosen);
                        screen.printInfo("Card selection sent. Waiting for server...");
                    } catch (RemoteException ex) {
                        screen.printError("Failed to send response: " + ex.getMessage());
                    }
                    yield this;
                }

                screen.printPrompt(promptText());
                yield this;
            }
            default -> {
                screen.printError("Unexpected event type: " + event.getClass().getSimpleName());
                yield this;
            }
        };
    }

    private void render(Screen screen) {
        screen.clear();
        screen.printGame(state, myID);
        if (request != null) {
            screen.printTakeCardRequest(request);
        }
        screen.printPrompt(promptText());
    }

    private void rebuildPickables() {
        upperPickable = new HashMap<>();
        lowerPickable = new HashMap<>();
        if (request == null || state == null) {
            return;
        }

        if (request.upperRow() > 0) {
            for (int i = 0; i < state.upperRow().size(); i++) {
                String id = state.upperRow().get(i);
                if (!isEventCard(id)) {
                    upperPickable.put(i + 1, id);
                }
            }
        }

        if (request.lowerRow() > 0) {
            for (int i = 0; i < state.lowerRow().size(); i++) {
                String id = state.lowerRow().get(i);
                if (!isEventCard(id)) {
                    lowerPickable.put(i + 1, id);
                }
            }
        }
    }

    private String promptText() {
        if (request == null) {
            return "> ";
        }
        String target;
        if (pickedUpper < request.upperRow() && pickedLower < request.lowerRow()) {
            target = "upper or lower";
        } else if (pickedUpper < request.upperRow()) {
            target = "upper";
        } else {
            target = "lower";
        }
        return "Pick from " + target + ": ";
    }

    private boolean isEventCard(String cardID) {
        return cards.stream()
                .filter(c -> c.getId().equals(cardID))
                .map(Card::toString)
                .findFirst()
                .orElse("")
                .startsWith("EVENT");
    }

    private static List<Card> loadTribeCards() {
        try {
            return CardLoader.loadTribeCard();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load tribe cards", e);
        }
    }
}

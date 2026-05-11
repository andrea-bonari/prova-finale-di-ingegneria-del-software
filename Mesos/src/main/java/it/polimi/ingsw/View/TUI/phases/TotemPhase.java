package it.polimi.ingsw.View.TUI.phases;

import it.polimi.ingsw.DTOs.ActionRequestDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.View.TUI.Phase;
import it.polimi.ingsw.View.TUI.Screen;
import it.polimi.ingsw.View.TUI.TuiEvent;

import java.rmi.RemoteException;
import java.util.List;

/**
 * TUI phase for handling a place-totem action request.
 * <p>
 * Displays available free path cards and prompts the user to select one
 * by letter. The selection is validated locally and forwarded to the
 * server via the {@code Session}.
 */
public class TotemPhase implements Phase {
    private final String myID;
    private GameDTO state;
    private ActionRequestDTO request;

    public TotemPhase(String myID, GameDTO state, ActionRequestDTO request) {
        this.myID = myID;
        this.state = state;
        this.request = request;
    }

    @Override
    public void onEnter(Screen screen) {
        render(screen);
    }

    @Override
    public Phase handle(TuiEvent event, Session session, Screen screen) {
        if (event instanceof TuiEvent.ServerGameUpdate e) {
            state = e.game();
            render(screen);
            return this;
        }

        if (event instanceof TuiEvent.ServerActionRequest e) {
            request = e.req();
            if (request.actionType() == ActionRequestDTO.Type.TAKE_CARD) {
                return new TakeCardPhase(myID, state, request);
            }
            return this;
        }

        if (event instanceof TuiEvent.ServerGameEnd e) {
            return new EndPhase(myID, e.finalState());
        }

        if (event instanceof TuiEvent.ServerMessage e) {
            screen.printInfo(e.message());
            return this;
        }

        if (event instanceof TuiEvent.ServerError e) {
            screen.printError(e.message());
            return this;
        }

        if (event instanceof TuiEvent.UserInput input) {
            if (state == null) {
                screen.printError("No game state available.");
                return this;
            }

            List<OfferCardDTO> freePaths = freePaths(state);
            String line = input.line().trim();
            if (line.length() != 1) {
                screen.printError("Invalid input! Use a single letter.");
                screen.printPrompt("> ");
                return this;
            }

            char pick = line.charAt(0);
            boolean valid = freePaths.stream().anyMatch(p -> p.id() == pick);
            if (!valid) {
                screen.printError("Invalid input! Try again.");
                screen.printPrompt("> ");
                return this;
            }

            if (session == null) {
                screen.printError("Not connected yet.");
                return this;
            }

            try {
                int slotIndex = Character.toLowerCase(pick) - 'a';
                session.placeTotem(slotIndex);
                screen.printInfo("Totem choice sent. Waiting for server...");
            } catch (RemoteException ex) {
                screen.printError("Failed to send response: " + ex.getMessage());
            }
            return this;
        }

        return this;
    }

    private void render(Screen screen) {
        screen.clear();
        screen.printGame(state, myID);
        screen.printTotemRequest(freePaths(state));
        screen.printPrompt("> ");
    }

    private List<OfferCardDTO> freePaths(GameDTO game) {
        if (game == null) {
            return List.of();
        }
        return game.path().stream()
                .filter(p -> p.occupantID() == null)
                .toList();
    }
}

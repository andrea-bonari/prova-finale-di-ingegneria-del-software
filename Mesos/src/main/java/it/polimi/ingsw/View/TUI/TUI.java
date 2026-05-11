package it.polimi.ingsw.View.TUI;

import it.polimi.ingsw.DTOs.ActionRequestDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyDTO;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.View.ViewInterface;
import it.polimi.ingsw.View.TUI.phases.LobbyPhase;

/**
 * Text-based user interface (TUI) implementation of the game's view.
 * <p>
 * This class connects the input reader, an internal event bus and the
 * various {@code Phase} implementations to present and interact with the
 * game through the console.
 */
public class TUI implements ViewInterface {
    private final EventBus bus = new EventBus();
    private final Screen screen = new Screen();
    private Phase currentPhase;
    private Session session;
    private String playerID;

    public TUI() {
    }

    @Override
    public void setController(Session session) {
        this.session = session;
    }

    @Override
    public void showLobby(LobbyDTO lobby) {
        bus.post(new TuiEvent.ServerLobbyUpdate(lobby));
    }

    @Override
    public void update(GameDTO game) {
        bus.post(new TuiEvent.ServerGameUpdate(game));
    }

    @Override
    public void request(ActionRequestDTO request) {
        bus.post(new TuiEvent.ServerActionRequest(request));
    }

    @Override
    public void showMessage(String message) {
        bus.post(new TuiEvent.ServerMessage(message));
    }

    @Override
    public void showError(String error) {
        bus.post(new TuiEvent.ServerError(error));
    }

    @Override
    public String requirePlayerUsername(boolean retry) {
        screen.clear();
        screen.printPrompt(retry ? "Username taken. Enter username: " : "Enter username: ");
        
        playerID = System.console().readLine().trim();
        
        return playerID;
    }

    @Override
    public void start() {
        new InputReader(bus);
        if (currentPhase == null) {
            currentPhase = new LobbyPhase(playerID);
            currentPhase.onEnter(screen);
        }

        while (true) {
            try {
                TuiEvent event = bus.take();
                Phase nextPhase = currentPhase.handle(event, session, screen);
                if (nextPhase != currentPhase) {
                    currentPhase = nextPhase;
                    currentPhase.onEnter(screen);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}

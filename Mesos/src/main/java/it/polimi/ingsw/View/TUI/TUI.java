package it.polimi.ingsw.View.TUI;

import it.polimi.ingsw.DTOs.ActionRequestDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyDTO;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.View.ViewInterface;
import it.polimi.ingsw.View.TUI.phases.LobbyPhase;

import java.util.Scanner;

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
        @SuppressWarnings("resource")
        Scanner scanner = new Scanner(System.in);
        playerID = scanner.nextLine().trim();
        return playerID;
    }

    @Override
    public void send(Object response) {
        throw new UnsupportedOperationException("Unimplemented method 'send'");
    }

    @Override
    public void start() {
        new InputReader(bus);
        if (currentPhase == null) {
            currentPhase = new LobbyPhase(playerID);
        }
        currentPhase.onEnter(screen);
        while (true) {
            try {
                TuiEvent event = bus.take();
                currentPhase = currentPhase.handle(event, session, screen);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}

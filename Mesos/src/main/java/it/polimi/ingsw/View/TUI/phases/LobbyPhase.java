package it.polimi.ingsw.View.TUI.phases;

import it.polimi.ingsw.DTOs.ActionRequestDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyDTO;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.View.TUI.Phase;
import it.polimi.ingsw.View.TUI.Screen;
import it.polimi.ingsw.View.TUI.TuiEvent;

import java.rmi.RemoteException;

/**
 * TUI phase that displays and manages the lobby state.
 * <p>
 * Shows the current lobby, allows the local player to toggle ready state
 * and to start the game (when permitted), and forwards server updates to
 * the screen.
 */
public class LobbyPhase implements Phase {
    private final String myID;
    private LobbyDTO lastLobby;
    private GameDTO lastGame;

    public LobbyPhase(String myID) {
        this.myID = myID;
    }

    @Override
    public void onEnter(Screen screen) {
        if (lastLobby != null) {
            screen.printLobby(lastLobby, myID);
        } else {
            screen.printInfo("Waiting for lobby update...");
        }
    }

    @Override
    public Phase handle(TuiEvent event, Session session, Screen screen) {
        return switch (event) {
            case TuiEvent.ServerLobbyUpdate e -> {
                lastLobby = e.lobby();
                screen.printLobby(lastLobby, myID);
                yield this;
            }
            case TuiEvent.ServerGameUpdate e -> {
                lastGame = e.game();
                screen.clear();
                screen.printGame(lastGame, myID);
                yield this;
            }
            case TuiEvent.ServerActionRequest e -> {
                ActionRequestDTO req = e.req();
                if (req.actionType() == ActionRequestDTO.Type.PLACE_TOTEM) {
                    yield new TotemPhase(myID, lastGame, req);
                }
                if (req.actionType() == ActionRequestDTO.Type.TAKE_CARD) {
                    yield new TakeCardPhase(myID, lastGame, req);
                }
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
                if (lastLobby == null) {
                    screen.printInfo("Waiting for lobby update...");
                    yield this;
                }

                String command = input.line().trim().toLowerCase();
                if (command.isEmpty()) {
                    yield this;
                }

                if (session == null) {
                    screen.printError("Not connected yet.");
                    yield this;
                }

                try {
                    switch (command) {
                        case "r" -> session.setReady(!isMeReady(lastLobby, myID));
                        case "ready" -> session.setReady(true);
                        case "unready" -> session.setReady(false);
                        case "start" -> session.startGame();
                        default -> screen.printError("Unknown command.");
                    }
                } catch (RemoteException ex) {
                    screen.printError("Failed to send lobby command: " + ex.getMessage());
                }
                yield this;
            }
        };
    }

    private boolean isMeReady(LobbyDTO lobby, String myID) {
        if (myID == null) {
            return false;
        }
        return lobby.players().stream()
                .filter(p -> p.nickname().equals(myID))
                .map(p -> p.ready())
                .findFirst()
                .orElse(false);
    }
}

package it.polimi.ingsw.View.TUI;

import it.polimi.ingsw.DTOs.ActionRequestDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyDTO;

public sealed interface TuiEvent {
    record ServerLobbyUpdate(LobbyDTO lobby) implements TuiEvent {}
    record ServerGameUpdate(GameDTO game) implements TuiEvent {}
    record ServerActionRequest(ActionRequestDTO req) implements TuiEvent {}
    record ServerGameEnd(GameDTO finalState) implements TuiEvent {}
    record ServerMessage(String message) implements TuiEvent {}
    record ServerError(String message) implements TuiEvent {}
    record UserInput(String line) implements TuiEvent {}
}

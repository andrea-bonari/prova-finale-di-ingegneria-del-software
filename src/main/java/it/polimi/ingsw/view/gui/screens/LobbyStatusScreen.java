package it.polimi.ingsw.view.gui.screens;

import it.polimi.ingsw.dtos.LobbyStatusDTO;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.view.gui.utils.GUICommons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.util.List;

public class LobbyStatusScreen extends Pane implements Screen {

    private VBox contentBox;

    public LobbyStatusScreen(LobbyStatusDTO.LobbyEntryDTO dto, Player me) {
        setPrefSize(800, 600);
        buildLayout(dto, me);
        updateLayout();
    }

    private void buildLayout(LobbyStatusDTO.LobbyEntryDTO dto, Player me) {
        contentBox = GUICommons.build(new VBox(16), box -> {
            box.setAlignment(Pos.TOP_CENTER);
            box.setPadding(new Insets(28));
            box.setStyle("-fx-background-color: rgba(0, 0, 0, 0.42); -fx-background-radius: 20; -fx-border-radius: 20; -fx-border-color: rgba(255, 255, 255, 0.16); -fx-border-width: 1;");
        });

        Label title = createTitle(dto.lobbyName() == null || dto.lobbyName().isBlank() ? "Lobby status" : dto.lobbyName());
        Label count = createInfoLabel("Players: " + dto.playerNames().size() + "/" + dto.maxPlayers());

        VBox playersBox = GUICommons.build(new VBox(10), box -> {
            box.setAlignment(Pos.TOP_CENTER);
        });

        List<String> playerNames = dto.playerNames();
        String currentPlayerName = me != null ? me.getNickname() : null;

        if (playerNames == null || playerNames.isEmpty()) {
            playersBox.getChildren().add(createInfoLabel("No players in lobby"));
        } else {
            for (String playerName : playerNames) {
                playersBox.getChildren().add(createPlayerLabel(playerName, playerName != null && playerName.equals(currentPlayerName)));
            }
        }

        Label waiting = GUICommons.build(createInfoLabel("Waiting for the lobby to fill up..."), label -> {
            label.setStyle(label.getStyle() + " -fx-opacity: 0.9;");
        });

        contentBox.getChildren().addAll(title, count, playersBox, waiting);
        getChildren().add(contentBox);

        widthProperty().addListener((obs, oldVal, newVal) -> updateLayout());
        heightProperty().addListener((obs, oldVal, newVal) -> updateLayout());

    }

    private void updateLayout() {
        double width = Math.max(getPrefWidth(), getWidth());
        double height = Math.max(getPrefHeight(), getHeight());

        double cardWidth = Math.min(560, Math.max(320, width - 80));

        contentBox.setPrefWidth(cardWidth);
        contentBox.setMaxWidth(cardWidth);
        contentBox.setLayoutX((width - cardWidth) / 2);
        contentBox.setLayoutY(Math.max(0, (height - contentBox.prefHeight(cardWidth)) / 2));
    }

    private Label createTitle(String text) {
        return GUICommons.build(new Label(text), label -> {
            label.setStyle("-fx-text-fill: white; -fx-font-size: 30px; -fx-font-family: 'kranky'; -fx-font-weight: bold;");
        });
    }

    private Label createInfoLabel(String text) {
        return GUICommons.build(new Label(text), label -> {
            label.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-family: 'SFTTR';");
        });
    }

    private Label createPlayerLabel(String text, boolean currentPlayer) {
        return GUICommons.build(new Label(text + (currentPlayer ? " (you)" : "")), label -> {
            label.setMaxWidth(Double.MAX_VALUE);
            label.setAlignment(Pos.CENTER_LEFT);
            label.setPadding(new Insets(10, 14, 10, 14));
            if (currentPlayer) {
                label.setStyle("-fx-text-fill: #fff4b8; -fx-font-size: 18px; -fx-font-family: 'SFTTR'; -fx-font-weight: bold; -fx-background-color: rgba(255, 215, 0, 0.18); -fx-background-radius: 12; -fx-border-color: rgba(255, 215, 0, 0.7); -fx-border-radius: 12; -fx-border-width: 1;");
            } else {
                label.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-family: 'SFTTR'; -fx-background-color: rgba(0, 0, 0, 0.32); -fx-background-radius: 12; -fx-border-color: rgba(255, 255, 255, 0.15); -fx-border-radius: 12; -fx-border-width: 1;");
            }
        });
    }
}

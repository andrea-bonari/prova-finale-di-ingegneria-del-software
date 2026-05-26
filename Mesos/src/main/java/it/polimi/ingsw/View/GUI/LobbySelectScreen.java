package it.polimi.ingsw.View.GUI;

import java.util.List;

import it.polimi.ingsw.Network.client.Session;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class LobbySelectScreen extends Pane {

    private static final double COMPACT_LAYOUT_BREAKPOINT = 920;

    private final Pane contentLayer = new Pane();

    private ImageView background;
    private VBox leftPanel;
    private VBox middlePanel;
    private VBox rightPanel;
    private ScrollPane lobbyScroll;
    private Button refreshButton;
    private TextField lobbyNameField;
    private Spinner<Integer> playersSpinner;
    private Button createButton;

    public LobbySelectScreen(List<String> lobbyNames, Session session) {
        setPrefSize(800, 600);

        background = GUICommons.createBackground("proprietary/animated_background.gif", 800, 600);
        getChildren().add(background);

        getChildren().add(contentLayer);

        leftPanel = new VBox(14);
        leftPanel.setAlignment(Pos.TOP_CENTER);
        leftPanel.setPadding(new Insets(30, 20, 30, 20));
        leftPanel.setPrefWidth(300);
        leftPanel.setStyle("-fx-background-color: rgba(0, 0, 0, 0.35); -fx-background-radius: 18; -fx-border-radius: 18; -fx-border-color: rgba(255, 255, 255, 0.2); -fx-border-width: 1;");

        Label selectLabel = createTitle("Select a lobby");
        leftPanel.getChildren().add(selectLabel);

        VBox lobbyList = new VBox(10);
        lobbyList.setAlignment(Pos.TOP_CENTER);
        lobbyList.setFillWidth(true);

        if (lobbyNames == null || lobbyNames.isEmpty()) {
            lobbyList.getChildren().add(createInfoLabel("No lobbies available"));
        } else {
            for (String lobbyName : lobbyNames) {
                Button joinButton = createActionButton(lobbyName);
                joinButton.setMaxWidth(Double.MAX_VALUE);
                joinButton.setOnAction(e -> {
                    try {
                        session.setLobby(lobbyName, 0);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
                lobbyList.getChildren().add(joinButton);
            }
        }

        lobbyScroll = new ScrollPane(lobbyList);
        lobbyScroll.setFitToWidth(true);
        lobbyScroll.setPrefViewportHeight(340);
        lobbyScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        lobbyScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        lobbyScroll.setMaxWidth(260);
        leftPanel.getChildren().add(lobbyScroll);

        refreshButton = createActionButton("Refresh");
        refreshButton.setMaxWidth(260);
        refreshButton.setOnAction(e -> {
            try {
                session.requestLobbyList();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        leftPanel.getChildren().add(refreshButton);

        middlePanel = new VBox(12);
        middlePanel.setAlignment(Pos.CENTER);
        middlePanel.setPrefWidth(140);

        Separator topSeparator = new Separator();
        topSeparator.setOpacity(0.75);
        topSeparator.setPrefWidth(60);

        Label orLabel = createInfoLabel("or");
        orLabel.setStyle(orLabel.getStyle() + " -fx-font-size: 22px;");

        Separator bottomSeparator = new Separator();
        bottomSeparator.setOpacity(0.75);
        bottomSeparator.setPrefWidth(60);

        middlePanel.getChildren().addAll(topSeparator, orLabel, bottomSeparator);

        rightPanel = new VBox(14);
        rightPanel.setAlignment(Pos.TOP_CENTER);
        rightPanel.setPadding(new Insets(30, 20, 30, 20));
        rightPanel.setPrefWidth(300);
        rightPanel.setStyle("-fx-background-color: rgba(0, 0, 0, 0.35); -fx-background-radius: 18; -fx-border-radius: 18; -fx-border-color: rgba(255, 255, 255, 0.2); -fx-border-width: 1;");

        Label createLabel = createTitle("Create a lobby");
        rightPanel.getChildren().add(createLabel);

        lobbyNameField = GUICommons.createTextField("Lobby name", 220);
        playersSpinner = new Spinner<>();
        playersSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(2, 5, 2));
        playersSpinner.setPrefWidth(220);
        playersSpinner.setEditable(false);
        playersSpinner.setStyle("-fx-font-size: 16px; -fx-font-family: 'kranky';");

        createButton = createActionButton("Create");
        createButton.setMaxWidth(220);
        createButton.setOnAction(e -> {
            String lobbyName = lobbyNameField.getText() == null ? "" : lobbyNameField.getText().trim();
            if (lobbyName.isEmpty()) {
                return;
            }

            try {
                session.setLobby(lobbyName, playersSpinner.getValue());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        rightPanel.getChildren().addAll(lobbyNameField, playersSpinner, createButton);

        widthProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayout());
        heightProperty().addListener((obs, oldVal, newVal) -> {
            background.setFitWidth(getWidth());
            background.setFitHeight(newVal.doubleValue());
            updateResponsiveLayout();
        });

        updateResponsiveLayout();
    }

    private void updateResponsiveLayout() {
        double width = Math.max(getPrefWidth(), getWidth());
        double height = Math.max(getPrefHeight(), getHeight());
        boolean compact = width < COMPACT_LAYOUT_BREAKPOINT;

        background.setFitWidth(width);
        background.setFitHeight(height);

        Node activeLayout = compact ? createCompactLayout() : createWideLayout();
        if (contentLayer.getChildren().isEmpty() || contentLayer.getChildren().get(0) != activeLayout) {
            contentLayer.getChildren().setAll(activeLayout);
        }

        double sideWidth = compact ? clamp(220, width - 48, 520) : 300;
        double middleWidth = compact ? sideWidth : 140;
        double panelPadding = compact ? 22 : 30;

        leftPanel.setPrefWidth(sideWidth);
        leftPanel.setMaxWidth(sideWidth);
        leftPanel.setPadding(new Insets(panelPadding, 20, panelPadding, 20));

        rightPanel.setPrefWidth(sideWidth);
        rightPanel.setMaxWidth(sideWidth);
        rightPanel.setPadding(new Insets(panelPadding, 20, panelPadding, 20));

        middlePanel.setPrefWidth(middleWidth);
        middlePanel.setMaxWidth(middleWidth);

        lobbyScroll.setMaxWidth(sideWidth);
        lobbyScroll.setPrefViewportHeight(compact ? Math.min(240, Math.max(180, height * 0.28)) : 340);

        refreshButton.setPrefWidth(sideWidth);
        refreshButton.setMaxWidth(sideWidth);

        lobbyNameField.setPrefWidth(sideWidth);
        lobbyNameField.setMaxWidth(sideWidth);

        playersSpinner.setPrefWidth(sideWidth);
        playersSpinner.setMaxWidth(sideWidth);

        createButton.setPrefWidth(sideWidth);
        createButton.setMaxWidth(sideWidth);

        activeLayout.applyCss();
        activeLayout.autosize();

        double layoutX = Math.max(0, (width - activeLayout.prefWidth(-1)) / 2);
        double layoutY = Math.max(0, (height - activeLayout.prefHeight(-1)) / 2);
        activeLayout.relocate(layoutX, layoutY);
    }

    private Node createWideLayout() {
        HBox layout = new HBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.getChildren().addAll(leftPanel, middlePanel, rightPanel);
        return layout;
    }

    private Node createCompactLayout() {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(24, 24, 24, 24));
        layout.getChildren().addAll(leftPanel, middlePanel, rightPanel);
        return layout;
    }

    private double clamp(double min, double value, double max) {
        return Math.max(min, Math.min(value, max));
    }

    private Label createTitle(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-font-family: 'kranky'; -fx-font-weight: bold;");
        return label;
    }

    private Label createInfoLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-family: 'kranky';");
        return label;
    }

    private Button createActionButton(String text) {
        Button button = new Button(text);
        button.setPrefHeight(44);
        button.setStyle("-fx-background-color: rgba(0, 0, 0, 0.75); -fx-text-fill: white; -fx-font-size: 16px; -fx-font-family: 'kranky'; -fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255, 255, 255, 0.2); -fx-border-width: 1;");
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: rgba(255, 255, 255, 0.15); -fx-text-fill: white; -fx-font-size: 16px; -fx-font-family: 'kranky'; -fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255, 255, 255, 0.4); -fx-border-width: 1;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: rgba(0, 0, 0, 0.75); -fx-text-fill: white; -fx-font-size: 16px; -fx-font-family: 'kranky'; -fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255, 255, 255, 0.2); -fx-border-width: 1;"));
        return button;
    }
}

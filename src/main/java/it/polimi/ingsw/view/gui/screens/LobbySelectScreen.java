package it.polimi.ingsw.view.gui.screens;

import it.polimi.ingsw.dtos.LobbyStatusDTO;
import it.polimi.ingsw.network.client.Session;
import it.polimi.ingsw.view.gui.utils.GUICommons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class LobbySelectScreen extends Pane implements Screen {

    private static final double COMPACT_LAYOUT_BREAKPOINT = 920;

    private final Pane contentLayer = new Pane();

    private VBox leftPanel;
    private VBox middlePanel;
    private VBox rightPanel;
    private ScrollPane lobbyScroll;
    private Button refreshButton;
    private TextField lobbyNameField;
    private Spinner<Integer> playersSpinner;
    private Button createButton;

    public LobbySelectScreen(LobbyStatusDTO dto, Session session) {
        setPrefSize(800, 600);
        buildLayout(dto, session);
        updateResponsiveLayout();
    }

    private void buildLayout(LobbyStatusDTO dto, Session session) {
        getChildren().add(contentLayer);

        contentLayer.layoutXProperty().bind(widthProperty().divide(2).subtract(contentLayer.widthProperty().divide(2)));
        contentLayer.layoutYProperty().bind(heightProperty().divide(2).subtract(contentLayer.heightProperty().divide(2)));

        leftPanel = GUICommons.build(new VBox(14), panel -> {
            panel.setAlignment(Pos.TOP_CENTER);
            panel.setPadding(new Insets(30, 20, 30, 20));
            panel.setPrefWidth(300);
            panel.setStyle("-fx-background-color: rgba(0, 0, 0, 0.35); -fx-background-radius: 18; -fx-border-radius: 18; -fx-border-color: rgba(255, 255, 255, 0.2); -fx-border-width: 1;");
        });

        leftPanel.getChildren().add(createTitle("Select a lobby"));

        VBox lobbyList = GUICommons.build(new VBox(10), list -> {
            list.setAlignment(Pos.TOP_CENTER);
            list.setFillWidth(true);
        });

        if (dto == null) {
            lobbyList.getChildren().add(createInfoLabel("No lobbies available"));
        } else {
            for (LobbyStatusDTO.LobbyEntryDTO lobby : dto.entries()) {
                if (lobby.playerNames().size() == lobby.maxPlayers()) continue;
                Button joinButton = GUICommons.build(GUICommons.createActionButton(lobby.lobbyName()), button -> {
                    button.setMaxWidth(Double.MAX_VALUE);
                    button.setOnAction(e -> {
                        try {
                            session.setLobby(lobby.lobbyName(), 0);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    });
                });

                lobbyList.getChildren().add(joinButton);
            }
        }

        lobbyScroll = GUICommons.build(new ScrollPane(lobbyList), scrollPane -> {
            scrollPane.setFitToWidth(true);
            scrollPane.setPrefViewportHeight(340);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
            scrollPane.setMaxWidth(260);
        });

        leftPanel.getChildren().add(lobbyScroll);

        refreshButton = GUICommons.build(GUICommons.createActionButton("Refresh"), button -> {
            button.setMaxWidth(260);

            button.setOnAction(e -> {
                try {
                    session.requestLobbyList();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        });

        leftPanel.getChildren().add(refreshButton);

        middlePanel = GUICommons.build(new VBox(12), panel -> {
            panel.setAlignment(Pos.CENTER);
            panel.setPrefWidth(140);
        });

        Separator topSeparator = GUICommons.build(new Separator(), separator -> {
            separator.setOpacity(0.75);
            separator.setPrefWidth(60);
        });

        Label orLabel = GUICommons.build(createInfoLabel("or"), label -> {
            label.setStyle(label.getStyle() + " -fx-font-size: 22px;");
        });

        Separator bottomSeparator = GUICommons.build(new Separator(), separator -> {
            separator.setOpacity(0.75);
            separator.setPrefWidth(60);
        });

        middlePanel.getChildren().addAll(topSeparator, orLabel, bottomSeparator);

        rightPanel = GUICommons.build(new VBox(14), panel -> {
            panel.setAlignment(Pos.TOP_CENTER);
            panel.setPadding(new Insets(30, 20, 30, 20));
            panel.setPrefWidth(300);
            panel.setStyle("-fx-background-color: rgba(0, 0, 0, 0.35); -fx-background-radius: 18; -fx-border-radius: 18; -fx-border-color: rgba(255, 255, 255, 0.2); -fx-border-width: 1;");
        });

        Label createLabel = createTitle("Create a lobby");
        rightPanel.getChildren().add(createLabel);

        lobbyNameField = GUICommons.createTextField("Lobby name", 220);

        playersSpinner = GUICommons.build(new Spinner<>(), spinner -> {
            spinner.getStyleClass().add(Spinner.STYLE_CLASS_SPLIT_ARROWS_HORIZONTAL);
            spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(2, 5, 2));
            spinner.setPrefWidth(220);
            spinner.setEditable(false);
            spinner.setStyle("""
                        -fx-background-color: black;
                        -fx-background-radius: 10px;
                        -fx-border-radius: 10px;
                        -fx-border-color: black;
                        -fx-border-width: 1px;
                        -fx-font-weight: bold;
                        -fx-font-size: 16px;
                        -fx-font-family: 'kranky';        
                    """);

            spinner.getEditor().setStyle("""
                        -fx-background-color: transparent;
                        -fx-text-fill: white;
                        -fx-alignment: center;
                    """);

            spinner.getStylesheets().add("""
                        data:text/css,
                    
                        .spinner .increment-arrow-button, .spinner .decrement-arrow-button {
                            -fx-background-color: transparent;
                            -fx-background-inset: 0;
                        }
                    
                        .spinner .increment-arrow-button:hover, .spinner .decrement-arrow-button:hover {
                            -fx-background-color: rgba(255, 255, 255, 0.15);
                        }
                    
                        .spinner .decrement-arrow-button {
                            -fx-background-radius: 10 0 0 10;
                        }
                    
                        .spinner .increment-arrow-button {
                            -fx-background-radius: 0 10 10 0;
                        }
                    """);
        });

        createButton = GUICommons.build(GUICommons.createActionButton("Create"), button -> {
            button.setMaxWidth(220);

            button.setOnAction(e -> {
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
        });

        rightPanel.getChildren().addAll(lobbyNameField, playersSpinner, createButton);

        widthProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayout());

    }

    private void updateResponsiveLayout() {
        double width = Math.max(getPrefWidth(), getWidth());
        double height = Math.max(getPrefHeight(), getHeight());
        boolean compact = width < COMPACT_LAYOUT_BREAKPOINT;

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

//        double layoutX = Math.max(0, (width - activeLayout.prefWidth(-1)) / 2);
//        double layoutY = Math.max(0, (height - activeLayout.prefHeight(-1)) / 2);
//        activeLayout.relocate(layoutX, layoutY);
    }

    private Node createWideLayout() {
        return GUICommons.build(new HBox(20), layout -> {
            layout.setAlignment(Pos.CENTER);
            layout.setPadding(new Insets(40));
            layout.getChildren().addAll(leftPanel, middlePanel, rightPanel);
        });
    }

    private Node createCompactLayout() {
        return GUICommons.build(new VBox(20), layout -> {
            layout.setAlignment(Pos.CENTER);
            layout.setPadding(new Insets(24, 24, 24, 24));
            layout.getChildren().addAll(leftPanel, middlePanel, rightPanel);
        });
    }

    private double clamp(double min, double value, double max) {
        return Math.max(min, Math.min(value, max));
    }

    private Label createTitle(String text) {
        return GUICommons.build(new Label(text), label -> {
            label.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-font-family: 'SFTTR'; -fx-font-weight: bold;");
        });
    }

    private Label createInfoLabel(String text) {
        return GUICommons.build(new Label(text), label -> {
            label.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-family: 'kranky';");
        });
    }
}

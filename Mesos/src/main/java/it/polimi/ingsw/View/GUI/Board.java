package it.polimi.ingsw.View.GUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.PlayerDTO;
import it.polimi.ingsw.View.GUI.BoardComponents.CardComponent;
import it.polimi.ingsw.View.GUI.BoardComponents.PlayerComponent;
import it.polimi.ingsw.View.GUI.Popup.CardModal;
import it.polimi.ingsw.View.GUI.Popup.Modal;
import it.polimi.ingsw.View.GUI.TexturedAssets.TutorialCards;
import it.polimi.ingsw.View.GUI.Utils.Vector2;

public class Board extends Pane {
    private List<PlayerComponent> playerComponents;
    private CardComponent deckCard;
    private List<PieceView> offerCards;
    private OrderView turnOrderCard;
    private List<PlayerView> totems;
    private GameDTO previousDTO;

    public Board(GameDTO gameDTO) {
        setPrefSize(1920, 1080);
        buildLayout(gameDTO);
    }

    private void buildLayout(GameDTO gameDTO) {
        // --- Layers ---
        VBox uiLayer = new VBox(0);
        uiLayer.setAlignment(Pos.TOP_LEFT);
        uiLayer.setPadding(new Insets(10, 0, 10, 20));
        uiLayer.prefWidthProperty().bind(widthProperty());
        uiLayer.prefHeightProperty().bind(heightProperty());

        Pane overlayLayer = new Pane();
        overlayLayer.setMouseTransparent(true); // clicks pass through to UI
        overlayLayer.prefWidthProperty().bind(widthProperty());
        overlayLayer.prefHeightProperty().bind(heightProperty());

        getChildren().addAll(uiLayer, overlayLayer);

        // --- Structure ---
        HBox topPart = new HBox(20);
        topPart.setFillHeight(false);
        HBox gameBoard = new HBox(20);
        VBox deck = new VBox(0);

        VBox pathContainer = new VBox(20);
        HBox topRow = new HBox(10);
        HBox bottomRow = new HBox(10);
        HBox path = new HBox(0);
        pathContainer.getChildren().addAll(topRow, path, bottomRow);
        gameBoard.getChildren().addAll(deck, pathContainer);

        VBox playerInfo = new VBox(0);
        playerInfo.setAlignment(Pos.TOP_RIGHT);
        playerInfo.setPadding(new Insets(10));
        playerInfo.setMinHeight(Region.USE_PREF_SIZE);
        playerInfo.setMaxHeight(Region.USE_PREF_SIZE);
        playerInfo.setMaxWidth(Region.USE_PREF_SIZE);
        playerInfo.setStyle("-fx-background-color: rgba(0, 0, 0, 0.42); -fx-background-radius: 20 0 0 20; -fx-border-radius: 20 0 0 20; -fx-border-color: rgba(255, 255, 255, 0.16); -fx-border-width: 1;");
        playerInfo.setSpacing(10);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox.setMargin(playerInfo, new Insets(70, 0, 0, 0));
        topPart.getChildren().addAll(gameBoard, spacer, playerInfo);

        HBox deckRow = new HBox(0);
        HBox cardRow = new HBox(4);
        HBox tutorialCards = new HBox(20);
        deckRow.getChildren().addAll(cardRow, tutorialCards);

        uiLayer.getChildren().addAll(topPart, deckRow);

        // deck
        deckCard = new CardComponent(GUICommons.url("proprietary/card_backs/card_back_1.png"), 0.2, false);
        deck.getChildren().add(deckCard);
        deck.setAlignment(Pos.CENTER);

        // Track
        int turnOrderCount = gameDTO.turnOrderCard().slots().size();
        turnOrderCard = new OrderView(
            GUICommons.url("proprietary/turn_order_cards/turn_order_card_%d.jpeg", turnOrderCount),
            0.2,
            turnOrderCount
        );

        offerCards = gameDTO.path().stream()
            .map(offerCardDTO -> new PieceView(
                GUICommons.url("proprietary/offer_cards/offer_card_%c.png", offerCardDTO.id()),
                0.2
            ))
            .collect(Collectors.toList());

        path.getChildren().add(turnOrderCard);
        path.getChildren().addAll(offerCards);

        // top and bottom rows
        topRow.getChildren().add(new CardComponent("", 0.2, false));
        bottomRow.getChildren().add(new CardComponent("", 0.2, false));

        // players
        playerComponents = gameDTO.players().stream()
            .map(playerDTO -> new PlayerComponent(playerDTO, null))
            .collect(Collectors.toList());

        playerInfo.getChildren().addAll(playerComponents);

        // tutorials 
        tutorialCards.getChildren().addAll(
            new CardComponent(GUICommons.url("proprietary/tutorial_cards/tutorial_card_1.png"), 0.2, true,
                () -> Modal.show(this, new CardModal(new TutorialCards.TutorialCardEvents()))
            ),
            new CardComponent(GUICommons.url("proprietary/tutorial_cards/tutorial_card_2.png"), 0.2, true,
                () -> Modal.show(this, new CardModal(new TutorialCards.TutorialCardEnd()))
            )
        );

        // totems
        totems = new ArrayList<>();
        for (int i = 0; i < turnOrderCount; i++) {
            final int positionIndex = gameDTO.turnOrderCard().slots().indexOf(
                gameDTO.players().get(i).id()
            );

            String color = switch (i) {
                case 0 -> "blue";
                case 1 -> "orange";
                case 2 -> "yellow";
                case 3 -> "purple";
                case 4 -> "white";
                default -> throw new IllegalArgumentException("Invalid player index: " + i);
            };

            PlayerView totem = new PlayerView(
                GUICommons.url("proprietary/totems/totem_%s.png", color), 
                0.1,
                () -> turnOrderCard.getAbsolutePositions().get(positionIndex)
            );

            overlayLayer.getChildren().add(totem);
            totems.add(totem);
        }

        update(gameDTO);
    }

    public void update(GameDTO gameDTO) {
        playerComponents.forEach(playerComponent -> {
            PlayerDTO updatedDTO = gameDTO.players().stream()
                .filter(p -> p.id().equals(playerComponent.getPlayerId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Player not found: " + playerComponent.getPlayerId()));

            playerComponent.update(updatedDTO);
        });


        if (previousDTO == null) {
            previousDTO = gameDTO;
            return;
        }

        int millis = 300;

        // This is quite dirty, i'll fix it later
        for (int i = 0; i < totems.size(); i++) {
            PlayerView totem = totems.get(i);

            String playerId;
            try {
                playerId = previousDTO.players().get(i).id();
            } catch (IndexOutOfBoundsException e) {
                continue;
            }

            int slotIndex = gameDTO.turnOrderCard().slots().indexOf(playerId);
            if (slotIndex >= 0) {
                Vector2 target = turnOrderCard.getAbsolutePositions().get(slotIndex);
                int turnCount = turnOrderCard.getAbsolutePositions().size();
                totem.setViewOrder((double) (turnCount - slotIndex));
                totem.MoveTo(target, millis);
                continue;
            }

            int offerIndex = -1;
            for (int k = 0; k < gameDTO.path().size(); k++) {
                if (playerId.equals(gameDTO.path().get(k).occupantID())) {
                    offerIndex = k;
                    break;
                }
            }

            if (offerIndex >= 0 && offerIndex < offerCards.size()) {
                Vector2 target = offerCards.get(offerIndex).getCenter();
                totem.setViewOrder(0);
                totem.MoveTo(target, millis);
                continue;
            }
        }

        previousDTO = gameDTO;
    }
}
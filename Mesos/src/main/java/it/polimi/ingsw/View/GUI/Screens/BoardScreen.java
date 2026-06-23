package it.polimi.ingsw.View.GUI.Screens;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.PlayerDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Cards.TribeCard;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Utils.InputValidator;
import it.polimi.ingsw.View.GUI.BoardComponents.*;
import it.polimi.ingsw.View.GUI.Modals.CardModal;
import it.polimi.ingsw.View.GUI.Modals.Modal;
import it.polimi.ingsw.View.GUI.TexturedAssets.TutorialCards;
import it.polimi.ingsw.View.GUI.Utils.GUICommons;
import it.polimi.ingsw.View.GUI.Utils.GameDTODiff;
import it.polimi.ingsw.View.GUI.Utils.Vector2;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BoardScreen extends Pane implements Screen {
    private static final double OFFER_CARD_SCALE = 0.2;
    private static final double NORMAL_CARD_SCALE = 0.2;
    private static final int TRANSITION_DURATION = 300;

    private List<PlayerComponent> playerComponents;
    private CardComponent deckCard;
    private List<OfferCardComponent> offerCards;
    private TurnOrderCardComponent turnOrderCard;
    private List<TotemComponent> totems;
    private GameDTO previousDTO;
    private final List<PickableCardComponent> topRowCards = Collections.synchronizedList(new ArrayList<>());
    private final List<PickableCardComponent> bottomRowCards = Collections.synchronizedList(new ArrayList<>());
    private Label counterLabel;
    private HBox topRow;
    private HBox bottomRow;
    private Pane overlayLayer;
    private HandComponent handComponent;
    private Player me;
    private Session session;

    private final HashMap<String, Card> cards;
    private final Object updateLock = new Object();
    private boolean updateRunning = false;
    private final Deque<GameDTO> queuedUpdates = new ArrayDeque<>();
    
    private final Map<Character, String> liveOfferOccupants = new ConcurrentHashMap<>();

    private int cardsToTakeUpper = 0;
    private int cardsToTakeLower = 0;
    private List<String> selectedCards = new ArrayList<>();

    public BoardScreen(GameDTO gameDTO, HashMap<String, Card> cards, List<OfferCard> path, Player me) {
        this.cards = cards;
        this.me = me;

        setPrefSize(1920, 1080);
        buildLayout(gameDTO);

        if (this.me != null) {
            syncHandWithPlayer();
        }
    }

    // Layout
    private void buildLayout(GameDTO gameDTO) {
        int turnOrderCount = gameDTO.turnOrderCard().slots().size();

        VBox uiLayer = GUICommons.build(new VBox(0), box -> {
            box.setAlignment(Pos.TOP_LEFT);
            box.setPadding(new Insets(10, 0, 0, 20));
            box.prefWidthProperty().bind(widthProperty());
            box.prefHeightProperty().bind(heightProperty());
        });

        overlayLayer = GUICommons.build(new Pane(), pane -> {
            pane.setMouseTransparent(true);
            pane.prefWidthProperty().bind(widthProperty());
            pane.prefHeightProperty().bind(heightProperty());
        });

        getChildren().addAll(uiLayer, overlayLayer);

        HBox topPart = GUICommons.build(new HBox(20), box -> box.setFillHeight(false));
        VBox gameBoard = buildGameBoard(gameDTO);

        VBox playerInfo = GUICommons.build(new VBox(10), box -> {
            box.setAlignment(Pos.TOP_RIGHT);
            box.setPadding(new Insets(10));
            box.setMinHeight(Region.USE_PREF_SIZE);
            box.setMaxHeight(Region.USE_PREF_SIZE);
            box.setMaxWidth(Region.USE_PREF_SIZE);
            box.setStyle("-fx-background-color: rgba(0,0,0,0.42);"
                    + "-fx-background-radius: 20 0 0 20;"
                    + "-fx-border-radius: 20 0 0 20;"
                    + "-fx-border-color: rgba(255,255,255,0.16);"
                    + "-fx-border-width: 1;");
            HBox.setMargin(box, new Insets(70, 0, 0, 0));
        });

        HBox counterHeader = GUICommons.build(new HBox(), header -> {
            header.setAlignment(Pos.CENTER);
            header.setPadding(new Insets(4, 0, 8, 0));
            header.setStyle("-fx-border-color: rgba(255,255,255,0.1); -fx-border-width: 0 0 1 0;");

            counterLabel = GUICommons.build(new Label(gameDTO.round() + "/10"), lbl -> {
                lbl.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
            });
            
            header.getChildren().add(counterLabel);
        });

        playerInfo.getChildren().add(counterHeader);

        playerComponents = gameDTO.players().stream()
                .map(dto -> new PlayerComponent(dto, cards))
                .collect(Collectors.toList());

        playerInfo.getChildren().addAll(playerComponents);
        
        Region hSpacer = GUICommons.build(new Region(), r -> HBox.setHgrow(r, Priority.ALWAYS));
        topPart.getChildren().addAll(gameBoard, hSpacer, playerInfo);

        handComponent = new HandComponent(List.of(), cards, this);
        HBox.setHgrow(handComponent, Priority.ALWAYS);
        handComponent.setMaxWidth(Double.MAX_VALUE);

        HBox tutorialCards = GUICommons.build(new HBox(20), hb -> {
            hb.setAlignment(Pos.CENTER_LEFT);
            hb.setPadding(new Insets(10, 20, 10, 20));
            hb.getChildren().addAll(
                    new CardComponent("proprietary/tutorial_cards/tutorial_card_1.png",
                            OFFER_CARD_SCALE, true,
                            () -> Modal.show(this, new CardModal(new TutorialCards.TutorialCardEvents()))),
                    new CardComponent("proprietary/tutorial_cards/tutorial_card_2.png",
                            OFFER_CARD_SCALE, true,
                            () -> Modal.show(this, new CardModal(new TutorialCards.TutorialCardEnd()))));
        });

        HBox deckRow = GUICommons.build(new HBox(20), hb -> {
            hb.setAlignment(Pos.BOTTOM_LEFT);
            hb.getChildren().addAll(handComponent, tutorialCards);
        });

        Region vSpacer = GUICommons.build(new Region(), r -> VBox.setVgrow(r, Priority.ALWAYS));
        uiLayer.getChildren().addAll(topPart, vSpacer, deckRow);

        // Totems
        totems = new ArrayList<>();
        String[] colors = { "blue", "orange", "yellow", "purple", "white" };
        for (int i = 0; i < turnOrderCount; i++) {
            if (i >= colors.length)
                throw new IllegalArgumentException("Invalid player index: " + i);

            TotemComponent totem = new TotemComponent(
                    GUICommons.resourceUrl("proprietary/totems/totem_%s.png", colors[i]),
                    0.1,
                    gameDTO.players().get(i).id());
            overlayLayer.getChildren().add(totem);
            totems.add(totem);
        }
    }

    private VBox buildGameBoard(GameDTO gameDTO) {
        topRow = new HBox(10);
        bottomRow = new HBox(10);

        Region topSpacer = GUICommons.build(new Region(), r -> HBox.setHgrow(r, Priority.ALWAYS));
        Region bottomSpacer = GUICommons.build(new Region(), r -> HBox.setHgrow(r, Priority.ALWAYS));
        topRow.getChildren().add(topSpacer);
        bottomRow.getChildren().add(bottomSpacer);

        topRow.getChildren().add(CardComponent.empty(NORMAL_CARD_SCALE));
        bottomRow.getChildren().add(CardComponent.empty(NORMAL_CARD_SCALE));

        VBox deck = new VBox(0);
        String era = gameDTO.round() == 10 ? "3_final" : String.valueOf(gameDTO.era());

        deckCard = GUICommons.build(
                new CardComponent(
                        String.format("proprietary/cards_backs/card_back_%s.png", era),
                        NORMAL_CARD_SCALE,
                        false),
                card -> deck.setAlignment(Pos.CENTER));
        deck.getChildren().add(deckCard);

        int turnOrderCount = gameDTO.turnOrderCard().slots().size();
        turnOrderCard = new TurnOrderCardComponent(
                String.format("proprietary/turn_order_cards/turn_order_card_%d.jpeg", turnOrderCount),
                OFFER_CARD_SCALE,
                turnOrderCount);

        HBox turnOrderBox = new HBox(0);
        turnOrderBox.getChildren().add(turnOrderCard);

        offerCards = gameDTO.path().stream()
                .map(dto -> new OfferCardComponent(
                        String.format("proprietary/offer_cards/offer_card_%c.png",
                                Character.toLowerCase(dto.id())),
                        OFFER_CARD_SCALE,
                        dto.id(),
                        this::moveTotem))
                .collect(Collectors.toList());

        HBox offerBox = new HBox(0);
        offerBox.getChildren().addAll(offerCards);

        HBox centerRow = new HBox(20);
        centerRow.getChildren().addAll(deck, turnOrderBox, offerBox);

        return GUICommons.build(new VBox(20), box -> box.getChildren().addAll(
                GUICommons.build(new ScrollPane(topRow), sp -> {
                    sp.setFitToHeight(true);
                    sp.setFitToWidth(true);
                    sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
                    sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                }),
                centerRow,
                GUICommons.build(new ScrollPane(bottomRow), sp -> {
                    sp.setFitToHeight(true);
                    sp.setFitToWidth(true);
                    sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
                    sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                })));
    }

    // Update pipeline
    public void update(GameDTO gameDTO) {
        gameDTO.path().forEach(dto -> {
            if (dto.occupantID() != null) {
                liveOfferOccupants.put(dto.id(), dto.occupantID());
            } else {
                liveOfferOccupants.remove(dto.id());
            }
        });

        synchronized (updateLock) {
            queuedUpdates.addLast(gameDTO);
            if (updateRunning)
                return;
            updateRunning = true;
        }

        new Thread(() -> {
            try {
                while (true) {
                    GameDTO current;
                    synchronized (updateLock) {
                        current = queuedUpdates.pollFirst();
                    }
                    if (current == null)
                        break;
                    applyUpdate(current);
                }
            } finally {
                synchronized (updateLock) {
                    updateRunning = false;
                }
            }
        }).start();
    }

    private void applyUpdate(GameDTO gameDTO) {
        GameDTODiff diff = new GameDTODiff(previousDTO, gameDTO);
        previousDTO = gameDTO;

        Platform.runLater(() -> {
            deckCard.updateImage("proprietary/cards_backs/card_back_%s.png".formatted(diff.getEraCardName()));
            counterLabel.setText(gameDTO.round() + "/10");
        });

        // Player panels
        Platform.runLater(() -> playerComponents.forEach(pc -> {
            PlayerDTO updated = diff.getPlayerDTO().stream()
                    .filter(p -> p.id().equals(pc.getPlayerId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Player not found: " + pc.getPlayerId()));
            pc.update(updated);
        }));

        // Totem positions
        Platform.runLater(() -> {
            diff.getTotemMovesToOfferCard().forEach((playerId, offerCardIndex) -> {
                OfferCardComponent offerCard = offerCards.get(offerCardIndex);
                offerCards.stream()
                        .filter(oc -> playerId.equals(oc.getOccupant()))
                        .findFirst()
                        .ifPresent(oc -> oc.setOccupant(null));

                TotemComponent totem = totemFor(playerId);
                totem.MoveTo(offerCard.getAbsoluteAnchor(), TRANSITION_DURATION);
                offerCard.setOccupant(playerId);
            });

            diff.getTotemMovesToTurnOrderCard().forEach((playerId, turnOrderIndex) -> {
                offerCards.stream()
                        .filter(oc -> playerId.equals(oc.getOccupant()))
                        .findFirst()
                        .ifPresent(oc -> oc.setOccupant(null));

                TotemComponent totem = totemFor(playerId);
                totem.MoveTo(turnOrderCard.getAbsolutePositions().get(turnOrderIndex), TRANSITION_DURATION);
                totem.toFront();
                totem.setViewOrder(gameDTO.turnOrderCard().slots().size() - turnOrderIndex);
            });
        });

        sleep(TRANSITION_DURATION + 50);

        Platform.runLater(() -> {
            diff.getCardsTakenFromOffer().forEach((cardId, playerId) -> {
                PickableCardComponent component;
                
                synchronized (topRowCards) {
                    synchronized (bottomRowCards) {
                        component = Stream.concat(topRowCards.stream(), bottomRowCards.stream())
                                .filter(c -> c.getCardId().equals(cardId))
                                .findFirst()
                                .orElse(null);
                    }
                }

                if (component == null) return;
                removeCardFromLists(component);

                if (playerId.equals(me.getId())) {
                    moveCardToDeck(component);
                } else {
                    PlayerComponent player = playerComponents.stream()
                        .filter(p -> p.getPlayerId().equals(playerId))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("Player not found: " + playerId));
                    component.moveShrinkingTo(player.getAbsolutePosition(), overlayLayer, TRANSITION_DURATION, 0.05, 50);
                }
            });

            // Cards discarded
            diff.getDiscardedCards().forEach(cardId -> {
                PickableCardComponent component;

                synchronized (topRowCards) {
                    synchronized (bottomRowCards) {
                        component = Stream.concat(topRowCards.stream(), bottomRowCards.stream())
                                .filter(c -> c.getCardId().equals(cardId))
                                .findFirst()
                                .orElse(null);
                    }
                }

                if (component != null) {
                    removeCardFromLists(component);
                    component.moveShrinkingTo(component.getAbsolutePosition(), overlayLayer, TRANSITION_DURATION, 0.0, 0);
                }
            });
        });

        // Block background loop briefly to let JavaFX finish updating the visual layout tree indices
        sleep(50); 

        // Cards entering the lower row from the deck
        diff.getCardsAddedToLower().forEach(cardId -> {
            Platform.runLater(() -> {
                PickableCardComponent component = buildBoardCard(cardId);
                bottomRowCards.add(component);
                deckCard.getChildren().add(component);
                component.moveToHbox(
                    bottomRow, 
                    overlayLayer, 
                    TRANSITION_DURATION,
                    (row, dummySlot) -> insertNodeIntoRow(dummySlot, cardId, row),
                    target -> addCardToRow((PickableCardComponent) target, bottomRow)
                );
            });

            sleep(TRANSITION_DURATION);
        });

        // Cards sliding from upper to lower row
        diff.getCardsMovedToLower().forEach(cardId -> {
            Platform.runLater(() -> {
                PickableCardComponent component;
                synchronized (topRowCards) {
                    component = topRowCards.stream()
                        .filter(c -> c.getCardId().equals(cardId))
                        .findFirst()
                        .orElse(null);
                }

                if (component == null) return;

                component.setLeftClickCallbackToRightClick();

                topRowCards.remove(component);
                bottomRowCards.add(component);
                
                component.moveToHbox(
                    bottomRow, 
                    overlayLayer, 
                    TRANSITION_DURATION,
                    (row, dummySlot) -> insertNodeIntoRow(dummySlot, cardId, row),
                    target -> addCardToRow((PickableCardComponent) target, bottomRow)
                );
            });
            
            sleep(TRANSITION_DURATION);
        });

        // Cards entering the upper row from the deck
        diff.getCardsAddedToUpper().forEach(cardId -> {
            Platform.runLater(() -> {
                PickableCardComponent component = buildBoardCard(cardId);
                topRowCards.add(component);

                component.setLeftClickCallbackToRightClick();
                deckCard.getChildren().add(component);
                component.moveToHbox(
                    topRow, 
                    overlayLayer, 
                    TRANSITION_DURATION,
                    (row, dummySlot) -> insertNodeIntoRow(dummySlot, cardId, row),
                    target -> addCardToRow((PickableCardComponent) target, topRow)
                );
            });
            sleep(TRANSITION_DURATION);
        });

        Platform.runLater(() -> {
            topRow.getChildren().stream()
                .filter(c -> c instanceof PickableCardComponent)
                .map(c -> (PickableCardComponent) c)
                .forEach(PickableCardComponent::setLeftClickCallbackToRightClick);
                
            bottomRow.getChildren().stream()
                .filter(c -> c instanceof PickableCardComponent)
                .map(c -> (PickableCardComponent) c)
                .forEach(PickableCardComponent::setLeftClickCallbackToRightClick);
        });
        
        Platform.runLater(this::syncHandWithPlayer);

        sleep(500);
    }

    // Card picking
    public void askPickCards(Session session, int[] cardsAmount) {
        new Thread(() -> {
            while (true) {
                synchronized (updateLock) {
                    if (!updateRunning) break;
                }
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            if(cardsAmount[0] == 0 && cardsAmount[1] == 0) {
                try {
                    session.takeCard(new ArrayList<>());
                } catch (Exception _) {
                }
                return;
            }

            Platform.runLater(() -> {
                this.session = session;
                cardsToTakeUpper = cardsAmount[0];
                cardsToTakeLower = cardsAmount[1];

                handComponent.setInstruction(getCardInstruction());

                synchronized (topRowCards) {
                    topRowCards.forEach(c -> c.setLeftClickCallbackToRightClick());
                    
                    if (cardsToTakeUpper > 0) {
                        topRowCards.stream()
                                .filter(c -> !cards.get(c.getCardId()).isEvent())
                                .forEach(c -> c.setLeftClickCallback(() -> {
                                    // Verify double-click guard
                                    if (cardsToTakeUpper > 0 && !selectedCards.contains(c.getCardId()) && tryPickCardCallback(c)) {
                                        takeCard(true, c);
                                    }
                                }));
                    }
                }

                synchronized (bottomRowCards) {
                    bottomRowCards.forEach(c -> c.setLeftClickCallbackToRightClick());
                    
                    if (cardsToTakeLower > 0) {
                        bottomRowCards.stream()
                                .filter(c -> !cards.get(c.getCardId()).isEvent())
                                .forEach(c -> c.setLeftClickCallback(() -> {
                                    // Verify double-click guard
                                    if (cardsToTakeLower > 0 && !selectedCards.contains(c.getCardId()) && tryPickCardCallback(c)) {
                                        takeCard(false, c);
                                    }
                                }));
                    }
                }
            });
        }).start();
    }

    public boolean tryPickCardCallback(PickableCardComponent card) {
        Card cardData = cards.get(card.getCardId());
        try {
            InputValidator.validate(me, cardData);
        } catch (Exception _) {
            return false;
        }
        me.addToTribe((TribeCard) cardData);
        return true;
    }

    private String getCardInstruction() {
        if (cardsToTakeUpper <= 0) {
            return String.format("Pick %d card%s from the lower row",
                    cardsToTakeLower, cardsToTakeLower == 1 ? "" : "s");
        } else if (cardsToTakeLower <= 0) {
            return String.format("Pick %d card%s from the upper row",
                    cardsToTakeUpper, cardsToTakeUpper == 1 ? "" : "s");
        } else {
            return String.format("Pick %d card%s from the upper row and %d card%s from the lower row",
                    cardsToTakeUpper, cardsToTakeUpper == 1 ? "" : "s",
                    cardsToTakeLower, cardsToTakeLower == 1 ? "" : "s");
        }
    }

    private void takeCard(boolean isUpper, PickableCardComponent component) {
        String cardId = component.getCardId();
        
        if (selectedCards.contains(cardId)) return;
        
        component.setLeftClickCallbackToRightClick();

        if (isUpper) {
            cardsToTakeUpper--;
            if (cardsToTakeUpper <= 0) {
                synchronized (topRowCards) {
                    topRowCards.forEach(c -> c.setLeftClickCallbackToRightClick());
                }
            }
        } else {
            cardsToTakeLower--;
            if (cardsToTakeLower <= 0) {
                synchronized (bottomRowCards) {
                    bottomRowCards.forEach(c -> c.setLeftClickCallbackToRightClick());
                }
            }
        }

        handComponent.setInstruction(getCardInstruction());
        selectedCards.add(cardId);

        removeCardFromLists(component);
        moveCardToDeck(component);

        if (cardsToTakeUpper <= 0 && cardsToTakeLower <= 0 || cantTakeMoreCards()) {
            syncHandWithPlayer();
            try {
                // Ensure array copy to avoid wiping reference
                session.takeCard(new ArrayList<>(selectedCards)); 
            } catch (Exception _) {
            }
            selectedCards.clear();
            handComponent.setInstruction("Wait for your turn to place your totem!");
        }
    }

    public boolean cantTakeMoreCards() {
        long cardAmounts = 0;
        synchronized (topRowCards) {
            synchronized (bottomRowCards) {
                cardAmounts += topRowCards.stream().filter(c -> {
                    try {
                        InputValidator.validate(me, cards.get(c.getCardId()));
                    } catch (Exception _) {
                        return false;
                    }

                    return true;
                }).count();

                cardAmounts += bottomRowCards.stream().filter(c -> {
                    try {
                        InputValidator.validate(me, cards.get(c.getCardId()));
                    } catch (Exception _) {
                        return false;
                    }

                    return true;
                }).count();
            }
        }

        return cardAmounts <= 0;
    }

    // Totem placement
    public void askPlaceTotem(Session session) {
        handComponent.setInstruction("Place your totem on an offer card!");
        this.session = session;
        
        offerCards.forEach(oc -> {
            char cardId = oc.getOfferCardId();
            if (!liveOfferOccupants.containsKey(cardId)) {
                oc.setHighlighted(true);
            } else {
                oc.setHighlighted(false);
            }
        });
    }

    private void moveTotem(char offerCardId) {
        if (liveOfferOccupants.containsKey(offerCardId)) {
            handComponent.setInstruction("That slot was just taken! Pick another available card.");
            askPlaceTotem(this.session);
            return;
        }

        offerCards.forEach(oc -> oc.setHighlighted(false));
        try {
            session.placeTotem(offerCardId);
        } catch (Exception _) {
        }
        handComponent.setInstruction("Wait for your turn to pick cards!");
    }

    // Helpers
    public void setPlayer(Player me) {
        this.me = me;
        syncHandWithPlayer();
    }

    private void syncHandWithPlayer() {
        if (handComponent == null || me == null || me.getTribe() == null)
            return;
        handComponent.updateCards(
                me.getTribe().getCards().stream().map(Card::getId).toList());
    }

    private void insertNodeIntoRow(javafx.scene.Node node, String cardId, HBox row) {
        boolean isBuilding = cards.get(cardId).isBuilding();

        if (isBuilding) {
            row.getChildren().add(node);
        } else {
            Region spacer = row.getChildren().stream()
                .filter(n -> n instanceof Region && HBox.getHgrow((Region) n) == Priority.ALWAYS)
                .map(n -> (Region) n)
                .findFirst()
                .orElseThrow();

            int spacerIndex = row.getChildren().indexOf(spacer);
            row.getChildren().add(spacerIndex, node);
        }
    }

    private void addCardToRow(PickableCardComponent component, HBox row) {
        insertNodeIntoRow(component, component.getCardId(), row);
    }

    private PickableCardComponent buildBoardCard(String cardId) {
        Card card = cards.get(cardId);
        return new PickableCardComponent(
                card.getTexturePaths(),
                NORMAL_CARD_SCALE,
                true,
                () -> {}, 
                () -> Modal.show(this, new CardModal(card)), 
                cardId);
    }

    private TotemComponent totemFor(String playerId) {
        return totems.stream()
                .filter(t -> t.getPlayerId().equals(playerId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Totem not found for player: " + playerId));
    }

    private void removeCardFromLists(PickableCardComponent component) {
        topRowCards.remove(component);
        bottomRowCards.remove(component);
    }

    private void moveCardToDeck(PickableCardComponent component) {
        Vector2 existingPos = handComponent.getExistingCardPosition(component.getCardId());
        if (existingPos != null) {
            component.moveShrinkingTo(existingPos, overlayLayer, TRANSITION_DURATION, 0.5, 0,
                () -> Platform.runLater(this::syncHandWithPlayer));
        } else {
            component.moveToHbox(handComponent.getCardsBox(), overlayLayer, TRANSITION_DURATION,
                target -> {
                    handComponent.getCardsBox().getChildren().add(target);
                    Platform.runLater(this::syncHandWithPlayer);
                });
        }
    }

    private void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
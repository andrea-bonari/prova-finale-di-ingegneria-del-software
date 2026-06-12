package it.polimi.ingsw.View.GUI.Screens;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Deque;
import java.util.stream.Collectors;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.PlayerDTO;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Cards.TribeCard;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Utils.InputValidator;
import it.polimi.ingsw.View.GUI.HandComponent;
import it.polimi.ingsw.View.GUI.BoardComponents.CardComponent;
import it.polimi.ingsw.View.GUI.BoardComponents.PickableCardComponent;
import it.polimi.ingsw.View.GUI.BoardComponents.OfferCardComponent;
import it.polimi.ingsw.View.GUI.BoardComponents.PlayerComponent;
import it.polimi.ingsw.View.GUI.BoardComponents.TotemComponent;
import it.polimi.ingsw.View.GUI.BoardComponents.TurnOrderCardComponent;
import it.polimi.ingsw.View.GUI.Modals.CardModal;
import it.polimi.ingsw.View.GUI.Modals.Modal;
import it.polimi.ingsw.View.GUI.Modals.PlayerViewModal;
import it.polimi.ingsw.View.GUI.TexturedAssets.TutorialCards;
import it.polimi.ingsw.View.GUI.Utils.GUICommons;
import it.polimi.ingsw.View.GUI.Utils.GameDTODiff;
import it.polimi.ingsw.View.GUI.Utils.Vector2;

public class BoardScreen extends Pane {
    private static final double offerCardScale = 0.2;
    private static final double normalCardScale = 0.17;
    private static final int TRANSITION_DURATION = 300;

    private List<PlayerComponent> playerComponents;
    private CardComponent deckCard;
    private List<OfferCardComponent> offerCards;
    private TurnOrderCardComponent turnOrderCard;
    private List<TotemComponent> totems;
    private GameDTO previousDTO;
    private List<PickableCardComponent> topRowCards;
    private List<PickableCardComponent> bottomRowCards;
    private HBox topRow;
    private HBox bottomRow;
    private Pane overlayLayer;
    private HandComponent handComponent;

    private Player me;

    private HashMap<String, Card> cards;
    private final Object updateLock = new Object();
    private boolean updateRunning;
    private final Deque<GameDTO> queuedUpdates = new ArrayDeque<>();

    private int cardsToTakeUpper = 0;
    private int cardsToTakeLower = 0;

    private List<String> selectedCards = new ArrayList<>();

    private Session session;

    public BoardScreen(GameDTO gameDTO, HashMap<String, Card> cards, List<OfferCard> path, Player me) {
        this.cards = cards;
        this.me = me;

        setPrefSize(1920, 1080);
        buildLayout(gameDTO);

        if (this.me != null) {
            syncHandWithPlayer();
        }
    }

    private void buildLayout(GameDTO gameDTO) {
        int turnOrderCount = gameDTO.turnOrderCard().slots().size();

        // Layers
        VBox uiLayer = GUICommons.build(new VBox(0), box -> {
            box.setAlignment(Pos.TOP_LEFT);
            box.setPadding(new Insets(10, 0, 0, 20));
            box.prefWidthProperty().bind(widthProperty());
            box.prefHeightProperty().bind(heightProperty());
        });

        overlayLayer = GUICommons.build(new Pane(), pane -> {
            pane.setMouseTransparent(true); // clicks pass through to UI
            pane.prefWidthProperty().bind(widthProperty());
            pane.prefHeightProperty().bind(heightProperty());
        });

        getChildren().addAll(uiLayer, overlayLayer);

        // Structure
        HBox topPart = GUICommons.build(new HBox(20), box -> {
            box.setFillHeight(false);
        });

        VBox gameBoard = GUICommons.build(new VBox(20), box -> {
            topRow = new HBox(10);
            bottomRow = new HBox(10);
            HBox centerRow = new HBox(20);

            VBox deck = new VBox(0);
            HBox turnOrder = new HBox(0);
            HBox offer = new HBox(0);

            centerRow.getChildren().addAll(deck, turnOrder, offer);
            box.getChildren().addAll(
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
                })
            );

            // deck card
            deckCard = GUICommons.build(
                    new CardComponent(String.format("proprietary/cards_backs/card_back_1.png"), normalCardScale, false),
                    card -> {
                        deck.setAlignment(Pos.CENTER);
                    });

            deck.getChildren().add(deckCard);

            // turn order card
            turnOrderCard = new TurnOrderCardComponent(
                    String.format("proprietary/turn_order_cards/turn_order_card_%d.jpeg", turnOrderCount),
                    offerCardScale,
                    turnOrderCount);

            turnOrder.getChildren().add(turnOrderCard);

            // offer cards
            offerCards = gameDTO.path().stream()
                    .map(offerCardDTO -> new OfferCardComponent(
                            String.format("proprietary/offer_cards/offer_card_%c.png",
                                    Character.toLowerCase(offerCardDTO.id())),
                            offerCardScale,
                            offerCardDTO.id(),
                            this::moveTotem
                        )
                    )
                    .collect(Collectors.toList());

            offer.getChildren().addAll(offerCards);
        });

        VBox playerInfo = GUICommons.build(new VBox(10), box -> {
            box.setAlignment(Pos.TOP_RIGHT);
            box.setPadding(new Insets(10));
            box.setMinHeight(Region.USE_PREF_SIZE);
            box.setMaxHeight(Region.USE_PREF_SIZE);
            box.setMaxWidth(Region.USE_PREF_SIZE);
            box.setStyle(
                    "-fx-background-color: rgba(0, 0, 0, 0.42); -fx-background-radius: 20 0 0 20; -fx-border-radius: 20 0 0 20; -fx-border-color: rgba(255, 255, 255, 0.16); -fx-border-width: 1;");
            HBox.setMargin(box, new Insets(70, 0, 0, 0));
        });

        Region spacer = GUICommons.build(new Region(), r -> {
            HBox.setHgrow(r, Priority.ALWAYS);
        });

        topPart.getChildren().addAll(gameBoard, spacer, playerInfo);

        Region verticalSpacer = GUICommons.build(new Region(), r -> {
            VBox.setVgrow(r, Priority.ALWAYS);
        });

        HBox deckRow = new HBox(0);
        handComponent = new HandComponent(List.of(), cards, this);
        HBox tutorialCards = new HBox(20);
        deckRow.setSpacing(20);
        deckRow.setAlignment(Pos.BOTTOM_LEFT);
        HBox.setHgrow(handComponent, Priority.ALWAYS);
        handComponent.setMaxWidth(Double.MAX_VALUE);
        tutorialCards.setAlignment(Pos.CENTER_LEFT);
        tutorialCards.setPadding(new Insets(10, 20, 10, 20));
        deckRow.getChildren().addAll(handComponent, tutorialCards);

        uiLayer.getChildren().addAll(topPart, verticalSpacer, deckRow);

        // top and bottom rows
        topRowCards = new ArrayList<>();
        bottomRowCards = new ArrayList<>();
        topRow.getChildren().add(CardComponent.empty(normalCardScale));
        bottomRow.getChildren().add(CardComponent.empty(normalCardScale));

        // players
        playerComponents = gameDTO.players().stream()
                .map(playerDTO -> new PlayerComponent(playerDTO, () -> {
                    Modal.show(this, new PlayerViewModal(playerDTO.tribe(), cards));
                }))
                .collect(Collectors.toList());

        playerInfo.getChildren().addAll(playerComponents);

        // tutorials
        tutorialCards.getChildren().addAll(
                new CardComponent(String.format("proprietary/tutorial_cards/tutorial_card_1.png"), offerCardScale, true,
                        () -> Modal.show(this, new CardModal(new TutorialCards.TutorialCardEvents()))),
                new CardComponent(String.format("proprietary/tutorial_cards/tutorial_card_2.png"), offerCardScale, true,
                        () -> Modal.show(this, new CardModal(new TutorialCards.TutorialCardEnd()))));

        // totems
        totems = new ArrayList<>();
        for (int i = 0; i < turnOrderCount; i++) {
            String color = switch (i) {
                case 0 -> "blue";
                case 1 -> "orange";
                case 2 -> "yellow";
                case 3 -> "purple";
                case 4 -> "white";
                default -> throw new IllegalArgumentException("Invalid player index: " + i);
            };

            TotemComponent totem = new TotemComponent(
                GUICommons.resourceUrl("proprietary/totems/totem_%s.png", color),
                0.1,
                gameDTO.players().get(i).id()
            );

            overlayLayer.getChildren().add(totem);
            totems.add(totem);
        }        
    }

    // THIS NEEDS TO BE TESTED
    public void update(GameDTO gameDTO) {
        synchronized (updateLock) {
            queuedUpdates.addLast(gameDTO);

            if (updateRunning) {
                return;
            }

            updateRunning = true;
        }

        // Updates are run sequentially in a separate thread to animate the changes
        // without blocking the JavaFX thread.
        new Thread(() -> {
            try {
                while (true) {
                    GameDTO currentDTO;

                    synchronized (updateLock) {
                        currentDTO = queuedUpdates.pollFirst();
                    }

                    if (currentDTO == null) {
                        break;
                    }

                    applyUpdate(currentDTO);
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

        // Update UI and player data
        Platform.runLater(() -> {
            playerComponents.forEach(playerComponent -> {
                PlayerDTO updatedDTO = diff.getPlayerDTO().stream()
                        .filter(p -> p.id().equals(playerComponent.getPlayerId()))
                        .findFirst()
                        .orElseThrow(
                                () -> new IllegalStateException("Player not found: " + playerComponent.getPlayerId()));

                playerComponent.update(updatedDTO);
            });
        });

        int totemPositionTimeout = TRANSITION_DURATION + 50;

        // Update totem positions
        Platform.runLater(() -> {
            diff.getTotemMovesToOfferCard().forEach((playerId, offerCardIndex) -> {
                moveTotemToOfferCard(playerId, offerCardIndex);
                offerCards.get(offerCardIndex).setOccupant(playerId);
            });

            diff.getTotemMovesToTurnOrderCard().forEach((playerId, turnOrderIndex) -> {
                offerCards.stream().filter(oc -> oc.getOccupant() == playerId)
                    .findFirst().ifPresent(oc -> oc.setOccupant(null));

                TotemComponent totem = totems.stream()
                        .filter(t -> t.getPlayerId().equals(playerId))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("Totem not found for player: " + playerId));

                if(!diff.getCardsAddedToLower().isEmpty()) {
                    totem.moveTo(() -> turnOrderCard.getAbsolutePositions().get(turnOrderIndex), TRANSITION_DURATION);
                } else {
                    totem.setAbsolutePosition(() -> turnOrderCard.getAbsolutePositions().get(turnOrderIndex));
                }

                totem.toFront();
                totem.setViewOrder(gameDTO.turnOrderCard().slots().size() - turnOrderIndex);
            });
        });

        try {
            Thread.sleep(totemPositionTimeout);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // TODO: move cards from offer to players, for now just remove
        Platform.runLater(() -> {
            diff.getCardsTakenFromOffer().forEach((card, _) -> destryCard(card));
        });

        // TODO: animate cards being discarded from lower row, for now just remove them
        Platform.runLater(() -> {
            diff.getDiscardedCards().forEach(this::destryCard);
        });

        // For each card added to the lower row, animate it moving from the deck to the
        // lower row
        diff.getCardsAddedToLower().forEach(cardId -> {
            Card card = cards.get(cardId);
            PickableCardComponent cardComponent = new PickableCardComponent(
                    card.getTexturePaths(),
                    normalCardScale,
                    true,
                    () -> {
                        Modal.show(this, new CardModal(card));
                    },
                    cardId);

            Platform.runLater(() -> {
                deckCard.getChildren().add(cardComponent);
                cardComponent.moveToHbox(bottomRow, overlayLayer, TRANSITION_DURATION);
            });

            bottomRowCards.add(cardComponent);

            try {
                Thread.sleep(TRANSITION_DURATION);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // for each card added to the upper row, animate it moving from the deck to the
        // upper row
        diff.getCardsAddedToUpper().forEach(cardId -> {
            Card card = cards.get(cardId);
            PickableCardComponent cardComponent = new PickableCardComponent(
                    card.getTexturePaths(),
                    normalCardScale,
                    true,
                    () -> {
                        Modal.show(this, new CardModal(card));
                    },
                    cardId);

            Platform.runLater(() -> {
                deckCard.getChildren().add(cardComponent);
                cardComponent.moveToHbox(topRow, overlayLayer, TRANSITION_DURATION);
            });

            topRowCards.add(cardComponent);

            try {
                Thread.sleep(TRANSITION_DURATION);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // for each card moved from upper to lower, animate it moving from the upper row
        // to the lower row
        diff.getCardsMovedToLower().forEach(cardId -> {
            PickableCardComponent cardComponent = topRowCards.stream()
                    .filter(c -> c.getCardId().equals(cardId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Card not found in upper row: " + cardId));

            Platform.runLater(() -> {
                cardComponent.moveToHbox(bottomRow, overlayLayer, TRANSITION_DURATION);
            });

            topRowCards.removeIf(c -> c.getCardId().equals(cardId));
            bottomRowCards.add(cardComponent);

            try {
                Thread.sleep(TRANSITION_DURATION);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    /**
     * Just destroys the card without animation
     * 
     * @param card the id of the card to destroy
     */
    private void destryCard(String card) {
        topRowCards.forEach(c -> {
            if (c.getCardId().equals(card)) {
                c.destroy();
            }
        });

        topRowCards.removeIf(c -> c.getCardId().equals(card));

        bottomRowCards.forEach(c -> {
            if (c.getCardId().equals(card)) {
                c.destroy();
            }
        });

        bottomRowCards.removeIf(c -> c.getCardId().equals(card));
    }

    private void moveTotemToOfferCard(String playerId, int offerCardIndex) {
        TotemComponent totem = totems.stream()
                .filter(t -> t.getPlayerId().equals(playerId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Totem not found for player: " + playerId));

        OfferCardComponent offerCard = offerCards.get(offerCardIndex);

        totem.MoveTo(offerCard.getAbsoluteAnchor(), TRANSITION_DURATION);
    }

    private void moveTotem(char offerCardId) {
        offerCards.forEach(oc -> {
            oc.setHighlighted(false);
        });

        try {
            session.placeTotem(offerCardId);
        } catch (Exception _) { }
    }

    private void takeCard(Boolean isUpper, String cardId) {
        if (isUpper) {
            cardsToTakeUpper--;

            if (cardsToTakeUpper == 0) {
                topRowCards.stream()
                        .forEach(c -> c.setLeftClickCallback(null));
            }
        } else {
            cardsToTakeLower--;

            if (cardsToTakeLower == 0) {
                bottomRowCards.stream()
                        .forEach(c -> c.setLeftClickCallback(null));
            }
        }

        selectedCards.add(cardId);
        topRowCards.stream().filter(c -> c.getCardId().equals(cardId)).findFirst()
                .ifPresent(c -> {
                    topRowCards.remove(c);
                    c.moveToHbox(handComponent.getCardsBox(), overlayLayer, TRANSITION_DURATION);
                });
            
        bottomRowCards.stream().filter(c -> c.getCardId().equals(cardId)).findFirst()
                .ifPresent(c -> {
                    bottomRowCards.remove(c);
                    c.moveToHbox(handComponent.getCardsBox(), overlayLayer, TRANSITION_DURATION);
                });

        handComponent.refreshListedCards();

        if (cardsToTakeUpper == 0 && cardsToTakeLower == 0) {
            try {
                session.takeCard(selectedCards);
            } catch (Exception _) {
            }
            selectedCards.clear();
        }
    }

    public boolean tryPickCardCallback(PickableCardComponent card) {
        Card cardData = cards.get(card.getCardId());

        try {
            InputValidator.validate(me, cardData);
        } catch (Exception _) {
            return false;
        }

        me.addToTribe((TribeCard)cardData);
        return true;
    }

    public void askPickCards(Session session, int[] cardsAmount) {
        this.session = session;

        topRowCards.stream().filter(c -> !cards.get(c.getCardId()).isEvent()).forEach(card -> {
            card.setLeftClickCallback(() -> {
                if(tryPickCardCallback(card)) {
                    takeCard(true, card.getCardId());
                }
            });
        });

        bottomRowCards.stream().filter(c -> !cards.get(c.getCardId()).isEvent()).forEach(card -> {
            card.setLeftClickCallback(() -> {
                if(tryPickCardCallback(card)) {
                    takeCard(false, card.getCardId());
                }
            });
        });
    }

    public void askPlaceTotem(Session session) {
        this.session = session;

        offerCards.stream().filter(oc -> oc.getOccupant() == null).forEach(oc -> {
            oc.setHighlighted(true);
        });
    }

    public void setPlayer(Player me) {
        this.me = me;
        syncHandWithPlayer();
    }

    private void syncHandWithPlayer() {
        if (handComponent == null || me == null || me.getTribe() == null) {
            return;
        }

        handComponent.updateCards(
                me.getTribe().getCards().stream()
                        .map(Card::getId)
                        .toList());
    }
}
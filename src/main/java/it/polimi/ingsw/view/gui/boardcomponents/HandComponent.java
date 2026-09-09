package it.polimi.ingsw.view.gui.boardcomponents;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.view.gui.modals.CardListModal;
import it.polimi.ingsw.view.gui.modals.Modal;
import it.polimi.ingsw.view.gui.utils.GUICommons;
import it.polimi.ingsw.view.gui.utils.TexturedAsset;
import it.polimi.ingsw.view.gui.utils.Vector2;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class HandComponent extends VBox {
    public static final int MAX_CARDS = 7;

    private List<String> cardIds;
    private HashMap<String, Card> cards;

    private HBox cardsBox;
    private Pane popupParent;
    private Label statusLabel;

    public HandComponent(List<String> cardIds, HashMap<String, Card> cards, Pane popupParent) {
        this.cardIds = cardIds;
        this.cards = cards;
        this.popupParent = popupParent;

        buildLayout();
        updateCards(cardIds);
    }

    private void buildLayout() {
        setPadding(new Insets(10));
        setAlignment(javafx.geometry.Pos.TOP_LEFT);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("""
                    -fx-background-color: rgba(0, 0, 0, 0.42);
                    -fx-background-radius: 20 20 0 0;
                    -fx-border-radius: 20 20 0 0;
                    -fx-border-color: rgba(255, 255, 255, 0.16);
                    -fx-border-width: 1;
                """);

        cardsBox = GUICommons.build(new HBox(10), hb -> {
            hb.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            hb.setPadding(new Insets(10, 20, 10, 20));
            hb.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(hb, Priority.ALWAYS);
        });

        statusLabel = GUICommons.build(new Label(), lbl -> {
            lbl.setStyle("-fx-text-fill: white; -fx-font-size: 20px;");
        });

        getChildren().addAll(
                statusLabel,
                cardsBox
        );
    }

    public void setInstruction(String instruction) {
        statusLabel.setText(instruction);
    }

    public void updateCards(List<String> cardIds) {
        this.cardIds = cardIds == null ? List.of() : List.copyOf(cardIds);
        refreshListedCards();
    }

    public Vector2 getCardAbsolutePosition(Card type) {
        return cardsBox.getChildren().stream()
                .filter(node -> node.getClass().equals(PickableCardComponent.class))
                .findFirst()
                .map(PickableCardComponent.class::cast)
                .map(PickableCardComponent::getAbsolutePosition)
                .orElse(null);
    }

    /**
     * Absolute scene position of the hand component itself.
     */
    public Vector2 getAbsolutePosition() {
        return GUICommons.getAbsoluteLocation(this);
    }

    /**
     * Returns the scene position of the existing card stack of the same type as cardId,
     * or null if no card of that type is in the hand yet.
     */
    public Vector2 getExistingCardPosition(String cardId) {
        Card incoming = cards.get(cardId);
        return cardsBox.getChildren().stream()
                .filter(n -> n instanceof PickableCardComponent pcc &&
                        cards.get(pcc.getCardId()).getClass().equals(incoming.getClass()))
                .map(n -> ((PickableCardComponent) n).getAbsolutePosition())
                .findFirst()
                .orElse(null);
    }

    public void refreshListedCards() {
        if (cardsBox == null) {
            return;
        }

        List<String> sortedCardIds = cardIds.stream()
                .sorted()
                .toList();

        LinkedHashMap<Class<? extends Card>, List<String>> cardsByType = new LinkedHashMap<>();
        for (String cardId : sortedCardIds) {
            Card card = cards.get(cardId);
            cardsByType.computeIfAbsent(card.getClass(), key -> new java.util.ArrayList<>()).add(cardId);
        }

        List<PickableCardComponent> cardComponents = cardsByType.values().stream()
                .map(this::buildCardComponent)
                .collect(Collectors.toList());

        cardsBox.getChildren().setAll(cardComponents);
    }

    private PickableCardComponent buildCardComponent(List<String> ids) {
        String representativeId = ids.get(ids.size() - 1);
        Class<?> cardClass = cards.get(representativeId).getClass();
        List<TexturedAsset> sameTypeCards = ids.stream()
                .map(cards::get)
                .filter(card -> card.getClass().equals(cardClass))
                .map(TexturedAsset.class::cast)
                .toList();

        return new PickableCardComponent(
                cards.get(representativeId).getTexturePaths(),
                0.2,
                true,
                () -> Modal.show(popupParent, new CardListModal(sameTypeCards)),
                representativeId
        );
    }

    public HBox getCardsBox() {
        return cardsBox;
    }
}

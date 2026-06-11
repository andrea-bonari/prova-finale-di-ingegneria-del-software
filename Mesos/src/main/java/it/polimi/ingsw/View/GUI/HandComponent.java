package it.polimi.ingsw.View.GUI;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.View.GUI.BoardComponents.CardComponent;
import it.polimi.ingsw.View.GUI.BoardComponents.PickableCardComponent;
import it.polimi.ingsw.View.GUI.Popup.CardListModal;
import it.polimi.ingsw.View.GUI.Popup.Modal;
import it.polimi.ingsw.View.GUI.Utils.GUICommons;
import it.polimi.ingsw.View.GUI.Utils.TexturedAsset;
import it.polimi.ingsw.View.GUI.Utils.Vector2;
import javafx.geometry.Insets;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;

public class HandComponent extends HBox {
    public static final int MAX_CARDS = 7;

    private List<String> cardIds;
    private HashMap<String, Card> cards;

    private HBox cardsBox;
    private Pane popupParent;

    public HandComponent(List<String> cardIds, HashMap<String, Card> cards, Pane popupParent) {
        this.cardIds = cardIds;
        this.cards = cards;
        this.popupParent = popupParent;

        buildLayout();
        updateCards(cardIds);
    }

    private void buildLayout() {
        setPadding(new Insets(10));
        setStyle("""
            -fx-background-color: rgba(0, 0, 0, 0.42);
            -fx-background-radius: 20 20 0 0;
            -fx-border-radius: 20 20 0 0;
            -fx-border-color: rgba(255, 255, 255, 0.16);
            -fx-border-width: 1;
        """);

        cardsBox =GUICommons.build(new HBox(10), hb -> {
            hb.setPrefWidth(Double.MAX_VALUE);
            hb.getChildren().add(
                CardComponent.empty(0.5)
            );
        });

        getChildren().addAll(
            // GUICommons.build(new ScoreView("t", ""), sw -> {}),
            cardsBox
        );
    }

    public void updateCards(List<String> cardIds) {
        this.cardIds = cardIds;
    }

    public Vector2 getCardAbsolutePosition(Card type) {
        return cardsBox.getChildren().stream()
            .filter(node -> node.getClass().equals(PickableCardComponent.class))
            .findFirst()
            .map(PickableCardComponent.class::cast)
            .map(PickableCardComponent::getAbsolutePosition)
            .orElse(null);
    }

    public void refreshListedCards() {
        List<String> sortedCardIds = cardIds.stream()
                .sorted()
                .toList();

        List<PickableCardComponent> cardComponents = cardsBox.getChildren().stream()
                .filter(node -> node.getClass().equals(PickableCardComponent.class))
                .map(PickableCardComponent.class::cast)
                .map(ccc -> resolveCardId(sortedCardIds, ccc.getCardId()))
                .map(id -> buildCardComponent(sortedCardIds, id))
                .collect(Collectors.toList());

        cardsBox.getChildren().setAll(cardComponents);
    }

    private String resolveCardId(List<String> sortedCardIds, String currentId) {
        Class<?> currentClass = cards.get(currentId).getClass();
        return sortedCardIds.stream()
                .filter(id -> cards.get(id).getClass().equals(currentClass))
                .findFirst()
                .orElse(currentId);
    }

    private PickableCardComponent buildCardComponent(List<String> sortedCardIds, String id) {
        Class<?> cardClass = cards.get(id).getClass();
        List<TexturedAsset> sameTypeCards = sortedCardIds.stream()
                .map(cards::get)
                .filter(card -> card.getClass().equals(cardClass))
                .map(TexturedAsset.class::cast)
                .toList();

        return new PickableCardComponent(
                cards.get(id).getTexturePaths(),
                0.5,
                true,
                () -> Modal.show(popupParent, new CardListModal(sameTypeCards)),
                id
        );
    }
}

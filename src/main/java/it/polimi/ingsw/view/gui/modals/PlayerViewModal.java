package it.polimi.ingsw.view.gui.modals;

import java.util.HashMap;
import java.util.List;

import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.view.gui.boardcomponents.CardComponent;
import it.polimi.ingsw.view.gui.utils.GUICommons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class PlayerViewModal extends VBox {

    private final HashMap<String, Card> cards;
    private HBox cardsContainer;

    public PlayerViewModal(List<String> cardIds, HashMap<String, Card> cards) {
        this.cards = cards;
        setPadding(new Insets(18));
        setStyle("-fx-background-color: rgba(0,0,0,0.46); -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255,255,255,0.08); -fx-border-width: 1;");
        setSpacing(10);
        setAlignment(Pos.CENTER);

        buildLayout();

        updateCards(cardIds);
    }

    private void buildLayout() {
        cardsContainer = GUICommons.build(new HBox(10), container -> {
            container.setAlignment(Pos.CENTER);
        });

        getChildren().addAll(cardsContainer);
    }

    private void updateCards(List<String> cardIds) {
        cardsContainer.getChildren().clear();

        HashMap<Class<? extends Card>, List<Card>> cardsByType = new HashMap<>();
        for (String id : cardIds) {
            Card card = cards.get(id);
            cardsByType.computeIfAbsent(card.getClass(), k -> new java.util.ArrayList<>()).add(card);
        }

        // Create a CardComponent for each group of cards
        for (List<Card> cards : cardsByType.values()) {
            CardComponent cardComponent = new CardComponent(
                    cards.getLast().getTexturePaths(),
                    0.3,
                    true,
                    () -> Modal.show(this, new CardModal(cards.getLast()))
            );
            cardsContainer.getChildren().add(cardComponent);
        }
    }
}

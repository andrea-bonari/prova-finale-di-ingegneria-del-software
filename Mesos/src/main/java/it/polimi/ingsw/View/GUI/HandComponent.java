package it.polimi.ingsw.View.GUI;

import java.util.HashMap;
import java.util.List;

import impl.org.controlsfx.collections.MappingChange.Map;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.View.GUI.Utils.GUICommons;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;

public class HandComponent extends Pane {
    public static final int MAX_CARDS = 7;

    private List<Integer> cardIds;
    private HashMap<Integer, Card> cards;

    public HandComponent(List<Integer> cardIds, HashMap<Integer, Card> cards) {
        this.cardIds = cardIds;
        this.cards = cards;
        buildLayout();
    }

    private void buildLayout() {
        getChildren().addAll(
            GUICommons.build(new HBox(20), container -> {

            })
        );
    }

    public void updateCards(List<Integer> cardIds) {
        this.cardIds = cardIds;
    }

    public List<Card> getCardsOfSameType(Card type) {
        return cardIds.stream()
            .map(id -> cards.get(id))
            .filter(card -> card.getClass().equals(type.getClass()))
            .toList();
    }
}

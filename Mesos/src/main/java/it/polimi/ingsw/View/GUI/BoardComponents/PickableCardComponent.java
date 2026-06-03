package it.polimi.ingsw.View.GUI.BoardComponents;

import java.util.List;

public class PickableCardComponent extends CardComponent {
    private final String cardId;

    public PickableCardComponent(List<String> cardImages, double scale, boolean interactable, Runnable onLeftClick, Runnable onRightClick, String cardId) {
        super(cardImages, scale, interactable, onLeftClick, onRightClick);
        this.cardId = cardId;
    }

    public String getCardId() {
        return cardId;
    }
}

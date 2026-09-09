package it.polimi.ingsw.view.gui.boardcomponents;

import java.util.List;

public class PickableCardComponent extends CardComponent {
    private final String cardId;

    public PickableCardComponent(List<String> cardImages, double scale, boolean interactable, Runnable onLeftClick, Runnable onRightClick, String cardId) {
        super(cardImages, scale, interactable, onLeftClick, onRightClick);
        this.cardId = cardId;
    }

    public PickableCardComponent(List<String> cardImages, double scale, boolean interactable, Runnable onClick, String cardId) {
        super(cardImages, scale, interactable, onClick, onClick);
        this.cardId = cardId;
    }

    @Override
    public String getCardId() {
        return cardId;
    }
}

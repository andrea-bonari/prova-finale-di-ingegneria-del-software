package it.polimi.ingsw.View.GUI.Popup;

import java.util.List;

import it.polimi.ingsw.View.GUI.BoardComponents.CardComponent;
import it.polimi.ingsw.View.GUI.Utils.TexturedAsset;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;

public class CardListModal extends HBox {
    public CardListModal(List<TexturedAsset> cards) {
        setSpacing(10);
        setAlignment(Pos.CENTER);

        List<CardComponent> cardComponents = cards.stream().map(card -> new CardComponent(card.getTexturePaths(), 4, true, 
            () -> Modal.show(this, new CardModal(card))
        )).toList();

        getChildren().addAll(cardComponents);
    }
}

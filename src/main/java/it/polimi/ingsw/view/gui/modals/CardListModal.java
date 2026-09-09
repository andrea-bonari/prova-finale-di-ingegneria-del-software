package it.polimi.ingsw.view.gui.modals;

import java.util.List;

import it.polimi.ingsw.view.gui.boardcomponents.CardComponent;
import it.polimi.ingsw.view.gui.utils.TexturedAsset;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;

public class CardListModal extends HBox {
    public CardListModal(List<TexturedAsset> cards) {
        setPadding(new Insets(18));
        setStyle("-fx-background-color: rgba(0,0,0,0.46); -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255,255,255,0.08); -fx-border-width: 1;");
        setSpacing(10);
        setAlignment(Pos.CENTER);
        setMaxSize(USE_COMPUTED_SIZE, USE_COMPUTED_SIZE); // prevent stretching to fill overlay

        List<CardComponent> cardComponents = cards.stream()
                .map(card -> new CardComponent(card.getTexturePaths(), 0.2, true,
                        () -> Modal.show(this, new CardModal(card))
                )).toList();
        getChildren().addAll(cardComponents);
    }
}

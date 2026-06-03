package it.polimi.ingsw.View.GUI.Popup;

import java.util.stream.Collectors;

import it.polimi.ingsw.View.GUI.GUICommons;
import it.polimi.ingsw.View.GUI.BoardComponents.CardComponent;
import it.polimi.ingsw.View.GUI.Utils.TexturedAsset;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public class CardModal extends HBox {
    public CardModal(TexturedAsset asset) {
        setBackground(Background.EMPTY);
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(24);
        setPadding(new Insets(18));
        setStyle("-fx-background-color: rgba(0,0,0,0.46); -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255,255,255,0.08); -fx-border-width: 1;");

        CardComponent card = new CardComponent(
            asset.getTexturePaths().stream()
                .map(GUICommons::url)
                .collect(Collectors.toList()),
            0.3
        );

        Label title = new Label(asset.getName());
        title.setWrapText(true);
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        TextFlow description = GUICommons.parseRichText(asset.getDescription());
        description.getChildren().forEach(node -> {
            if (node instanceof Text text) {
                text.setFill(Color.WHITE);
            }
        });

        ScrollPane descriptionScroll = new ScrollPane(description);
        descriptionScroll.setFitToWidth(true);
        descriptionScroll.setPannable(true);
        descriptionScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        descriptionScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        descriptionScroll.setBackground(Background.EMPTY);
        descriptionScroll.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0; -fx-control-inner-background: transparent;");
        description.setStyle("-fx-background-color: transparent;");

        descriptionScroll.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                Region viewport = (Region) descriptionScroll.lookup(".viewport");
                if (viewport != null) {
                    viewport.setBackground(Background.EMPTY);
                    viewport.setStyle("-fx-background-color: transparent;");
                }
                Region content = (Region) descriptionScroll.lookup(".content");
                if (content != null) {
                    content.setBackground(Background.EMPTY);
                    content.setStyle("-fx-background-color: transparent;");
                }
            }
        });

        VBox textColumn = new VBox(10, title, descriptionScroll);
        textColumn.setAlignment(Pos.TOP_LEFT);
        textColumn.setFillWidth(true);
        textColumn.setMaxWidth(Double.MAX_VALUE);
        textColumn.setPadding(new Insets(6, 0, 6, 0));
        textColumn.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(descriptionScroll, Priority.ALWAYS);

        HBox.setHgrow(textColumn, Priority.ALWAYS);
        getChildren().addAll(card, textColumn);

        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                prefWidthProperty().bind(newScene.widthProperty().multiply(0.75));
                maxWidthProperty().bind(newScene.widthProperty().multiply(0.75));
                prefHeightProperty().bind(card.heightProperty());
                maxHeightProperty().bind(card.heightProperty());
            } else {
                prefWidthProperty().unbind();
                maxWidthProperty().unbind();
                prefHeightProperty().unbind();
                maxHeightProperty().unbind();
            }
        });
    }
}
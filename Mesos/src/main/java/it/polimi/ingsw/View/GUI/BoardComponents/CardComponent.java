package it.polimi.ingsw.View.GUI.BoardComponents;

import java.util.ArrayList;
import java.util.List;

import it.polimi.ingsw.View.GUI.Utils.Constants;
import it.polimi.ingsw.View.GUI.Utils.Vector2;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;

public class CardComponent extends Pane {
    public CardComponent(String cardImage, double scale, boolean interactable, Runnable onLeftClick, Runnable onRightClick) {
        this(cardImage == null || cardImage.isBlank() ? List.of() : List.of(cardImage), scale, interactable, onLeftClick, onRightClick);
    }

    public CardComponent(List<String> cardImages, double scale, boolean interactable, Runnable onLeftClick, Runnable onRightClick) {
        Constants.TurnOrderCardSize.multiply(scale).setPaneSize(this);

        setStyle("-fx-background-color: transparent;");

        rebuildImages(cardImages);

        if(interactable) {
            setCursor(Cursor.HAND);

            setOnMouseEntered(e -> {
                setScaleX(1.05);
                setScaleY(1.05);
            });
            setOnMouseExited(e -> {
                setScaleX(1.0);
                setScaleY(1.0);
            });

            setOnMouseClicked(e -> {
                if(e.getButton() == MouseButton.PRIMARY) {
                    if(onLeftClick != null) onLeftClick.run();
                } else if(e.getButton() == MouseButton.SECONDARY) {
                    if(onRightClick != null) onRightClick.run();
                }
            });
        }
    }

    public Vector2 getSize() {
        return new Vector2((int) getPrefWidth(), (int) getPrefHeight());
    }

    public CardComponent(String cardImage, double scale) {
        this(cardImage, scale, false, null, null);
    }

    public CardComponent(List<String> cardImages, double scale) {
        this(cardImages, scale, false, null, null);
    }

    public CardComponent(String cardImage, double scale, boolean interactable, Runnable onClick) {
        this(cardImage, scale, interactable, onClick, onClick);
    }

    public CardComponent(List<String> cardImages, double scale, boolean interactable, Runnable onClick) {
        this(cardImages, scale, interactable, onClick, onClick);
    }

    public CardComponent(String cardImage, double scale, boolean interactable) {
        this(cardImage, scale, interactable, null, null);
    }

    public CardComponent(List<String> cardImages, double scale, boolean interactable) {
        this(cardImages, scale, interactable, null, null);
    }

    public void updateImage(String newImage) {
        rebuildImages(newImage == null || newImage.isBlank() ? List.of() : List.of(newImage));
    }

    public void updateImages(List<String> newImages) {
        rebuildImages(newImages);
    }

    private void rebuildImages(List<String> cardImages) {
        List<ImageView> overlays = new ArrayList<>();

        if (cardImages != null) {
            for (String cardImage : cardImages) {
                if (cardImage == null || cardImage.isBlank()) {
                    continue;
                }

                ImageView imageView = new ImageView(new Image(cardImage, true));
                imageView.setFitWidth(getPrefWidth() > 0 ? getPrefWidth() : getMinWidth());
                imageView.setFitHeight(getPrefHeight() > 0 ? getPrefHeight() : getMinHeight());
                imageView.setPreserveRatio(false);
                imageView.setSmooth(true);
                imageView.setMouseTransparent(true);
                overlays.add(imageView);
            }
        }

        getChildren().setAll(overlays);
    }
}

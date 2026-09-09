package it.polimi.ingsw.view.gui.boardcomponents;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import it.polimi.ingsw.view.gui.utils.Constants;
import it.polimi.ingsw.view.gui.utils.GUICommons;
import it.polimi.ingsw.view.gui.utils.Vector2;
import javafx.animation.AnimationTimer;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class CardComponent extends Pane {
    private Runnable onLeftClick;
    private Runnable onRightClick;

    public CardComponent(String cardImage, double scale, boolean interactable, Runnable onLeftClick, Runnable onRightClick) {
        this(cardImage == null || cardImage.isBlank() ? List.of() : List.of(cardImage), scale, interactable, onLeftClick, onRightClick);
    }

    public CardComponent(List<String> cardImages, double scale, boolean interactable, Runnable onLeftClick, Runnable onRightClick) {
        Constants.TurnOrderCardSize.multiply(scale).setPaneSize(this);

        this.onLeftClick = onLeftClick;
        this.onRightClick = onRightClick;

        setStyle("-fx-background-color: transparent;");
        rebuildImages(cardImages);

        if (interactable) {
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
                if (e.getButton() == MouseButton.PRIMARY) {
                    if (this.onLeftClick != null) this.onLeftClick.run();
                } else if (e.getButton() == MouseButton.SECONDARY) {
                    if (this.onRightClick != null) this.onRightClick.run();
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
            cardImages.stream().filter(img -> img != null && !img.isBlank()).map(GUICommons::resourceUrl).forEach(cardImage -> {
                if (cardImage == null || cardImage.isBlank()) {
                    return;
                }

                try {
                    ImageView imageView = new ImageView(new Image(cardImage, true));
                    imageView.setFitWidth(getPrefWidth() > 0 ? getPrefWidth() : getMinWidth());
                    imageView.setFitHeight(getPrefHeight() > 0 ? getPrefHeight() : getMinHeight());
                    imageView.setPreserveRatio(false);
                    imageView.setSmooth(true);
                    imageView.setMouseTransparent(true);
                    overlays.add(imageView);
                } catch (Exception e) {
                    e.printStackTrace();
                    System.err.println("Failed to load image: " + cardImage);
                    return;
                }
            });
        }

        getChildren().setAll(overlays);
    }

    public void moveTo(Vector2 targetPos, Pane newParent, int millis) {
        Pane originalParent = (Pane) getParent();
        int originalIndex = originalParent.getChildren().indexOf(this);

        Pane placeholder = makePlaceholder();
        originalParent.getChildren().set(originalIndex, placeholder);

        Bounds boundsInScene = localToScene(getBoundsInLocal());
        Point2D localInNewParent = newParent.sceneToLocal(boundsInScene.getMinX(), boundsInScene.getMinY());
        Vector2 startPos = new Vector2(localInNewParent.getX(), localInNewParent.getY());

        setManaged(false);
        newParent.getChildren().add(this);
        toFront();

        GUICommons.moveLayout(this, startPos, targetPos, millis,
                () -> originalParent.getChildren().remove(placeholder));
    }

    private Pane makePlaceholder() {
        Pane p = new Pane();
        p.setPrefWidth(getPrefWidth());
        p.setPrefHeight(getPrefHeight());
        p.setMouseTransparent(true);
        return p;
    }

    public void moveShrinkingTo(Vector2 targetScenePos, Pane overlayParent, int millis,
                                double finalScale, int millisBeforeDestruction, Runnable onComplete) {
        Pane originalParent = (Pane) getParent();

        Bounds boundsInScene = localToScene(getBoundsInLocal());
        Point2D startLocal = overlayParent.sceneToLocal(boundsInScene.getMinX(), boundsInScene.getMinY());
        Vector2 startPos = new Vector2(startLocal.getX(), startLocal.getY());

        Point2D targetLocal = overlayParent.sceneToLocal(targetScenePos.x(), targetScenePos.y());
        Vector2 targetPos = new Vector2(targetLocal.getX(), targetLocal.getY());

        Vector2 delta = targetPos.subtract(startPos);
        double startScaleX = getScaleX(), startScaleY = getScaleY();

        if (originalParent != null) originalParent.getChildren().remove(this);
        setManaged(false);
        overlayParent.getChildren().add(this);
        toFront();
        setLayoutX(startPos.x());
        setLayoutY(startPos.y());

        GUICommons.animate(millis, t -> {
            Vector2 pos = startPos.add(delta.multiply(t));
            setLayoutX(pos.x());
            setLayoutY(pos.y());
            setScaleX(startScaleX + (finalScale - startScaleX) * t);
            setScaleY(startScaleY + (finalScale - startScaleY) * t);
        }, () -> {
            if (millisBeforeDestruction >= 0) {
                GUICommons.animate(millisBeforeDestruction, _ -> {
                }, () -> {
                    overlayParent.getChildren().remove(this);
                    if (onComplete != null) onComplete.run();
                });
            } else if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    // Backward-compatible overload
    public void moveShrinkingTo(Vector2 targetScenePos, Pane overlayParent, int millis,
                                double finalScale, int millisBeforeDestruction) {
        moveShrinkingTo(targetScenePos, overlayParent, millis, finalScale, millisBeforeDestruction, null);
    }

    // Replace your existing moveToHbox method with this:
    public void moveToHbox(HBox hbox, Pane parent, int millis,
                           BiConsumer<HBox, Pane> slotPlacementLogic,
                           Consumer<CardComponent> slotInserter) {
        Pane placeholder = null;
        Pane originalParent = getParent() instanceof Pane p ? p : null;
        Bounds boundsInScene = localToScene(getBoundsInLocal());

        setManaged(false);

        if (originalParent instanceof VBox || originalParent instanceof HBox) {
            placeholder = new Pane();
            placeholder.setPrefWidth(getPrefWidth());
            placeholder.setPrefHeight(getPrefHeight());
            placeholder.setMouseTransparent(true);
            int originalIndex = originalParent.getChildren().indexOf(this);
            originalParent.getChildren().set(originalIndex, placeholder);
        } else if (originalParent != null) {
            originalParent.getChildren().remove(this);
        }

        Point2D localInParent = parent.sceneToLocal(boundsInScene.getMinX(), boundsInScene.getMinY());

        parent.getChildren().add(this);
        toFront();
        setLayoutX(localInParent.getX());
        setLayoutY(localInParent.getY());

        Pane hboxSlot = new Pane();
        hboxSlot.setPrefWidth(getPrefWidth());
        hboxSlot.setPrefHeight(getPrefHeight());
        hboxSlot.setVisible(false);
        hboxSlot.setMouseTransparent(true);

        slotPlacementLogic.accept(hbox, hboxSlot);

        hbox.applyCss();
        hbox.layout();

        Bounds slotInScene = hboxSlot.localToScene(hboxSlot.getBoundsInLocal());
        Point2D targetInParent = parent.sceneToLocal(slotInScene.getMinX(), slotInScene.getMinY());

        Vector2 startPos = new Vector2(localInParent.getX(), localInParent.getY());
        Vector2 targetPos = new Vector2(targetInParent.getX(), targetInParent.getY());
        Vector2 delta = targetPos.subtract(startPos);
        final long startTime = System.nanoTime();
        final Pane finalPlaceholder = placeholder;

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                double t = Math.min(1.0, (double) (now - startTime) / (millis * 1_000_000L));
                double eased = t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;

                Vector2 newPos = startPos.add(delta.multiply(eased));
                setLayoutX(newPos.x());
                setLayoutY(newPos.y());

                if (t >= 1.0) {
                    stop();

                    if (finalPlaceholder != null) {
                        ((Pane) finalPlaceholder.getParent()).getChildren().remove(finalPlaceholder);
                    }

                    hbox.getChildren().remove(hboxSlot);
                    parent.getChildren().remove(CardComponent.this);
                    setManaged(true);

                    slotInserter.accept(CardComponent.this);
                }
            }
        }.start();
    }

    public void moveToHbox(HBox hbox, Pane parent, int millis, Consumer<CardComponent> slotInserter) {
        moveToHbox(hbox, parent, millis, (row, slot) -> row.getChildren().add(slot), slotInserter);
    }

    public void moveToHbox(HBox hbox, Pane parent, int millis) {
        moveToHbox(
                hbox,
                parent,
                millis,
                (row, slot) -> row.getChildren().add(slot),
                c -> hbox.getChildren().add(c)
        );
    }

    public void destroy() {
        if (getParent() != null) {
            ((Pane) getParent()).getChildren().remove(this);
        }
    }

    public void setCallback(Runnable onLeftClick, Runnable onRightClick) {
        this.onLeftClick = onLeftClick;
        this.onRightClick = onRightClick;
    }

    public void setLeftClickCallback(Runnable onLeftClick) {
        this.onLeftClick = onLeftClick;
    }

    public void setLeftClickCallbackToRightClick() {
        this.onLeftClick = this.onRightClick;
    }

    public void setRightClickCallback(Runnable onRightClick) {
        this.onRightClick = onRightClick;
    }

    public void setCallback(Runnable onClick) {
        setCallback(onClick, onClick);
    }

    public Vector2 getAbsolutePosition() {
        return GUICommons.getAbsoluteLocation(this);
    }

    public static CardComponent empty(double scale) {
        return GUICommons.build(new CardComponent((String) null, scale), card -> {
            card.setPrefWidth(0);
        });
    }

    public String getCardId() {
        return "";
    }
}

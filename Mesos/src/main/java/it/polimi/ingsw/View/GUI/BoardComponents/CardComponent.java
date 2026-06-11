package it.polimi.ingsw.View.GUI.BoardComponents;

import java.util.ArrayList;
import java.util.List;

import it.polimi.ingsw.View.GUI.Utils.Constants;
import it.polimi.ingsw.View.GUI.Utils.GUICommons;
import it.polimi.ingsw.View.GUI.Utils.Vector2;
import javafx.animation.AnimationTimer;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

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

    public void moveTo(Vector2 targetPos, StackPane newParent, int millis) {
        Pane placeholder = new Pane();
        placeholder.setPrefWidth(getPrefWidth());
        placeholder.setPrefHeight(getPrefHeight());
        placeholder.setVisible(true);
        placeholder.setMouseTransparent(true);

        setManaged(false);

        Pane originalParent = (Pane) getParent();
        int originalIndex = originalParent.getChildren().indexOf(this);

        Bounds boundsInScene = localToScene(getBoundsInLocal());
        Point2D localInNewParent = newParent.sceneToLocal(boundsInScene.getMinX(), boundsInScene.getMinY());

        originalParent.getChildren().set(originalIndex, placeholder);
        newParent.getChildren().add(this);
        toFront();

        setLayoutX(localInNewParent.getX());
        setLayoutY(localInNewParent.getY());

        Vector2 startPos = new Vector2(localInNewParent.getX(), localInNewParent.getY());
        Vector2 delta = targetPos.subtract(startPos);
        final long startTime = System.nanoTime();

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                double t = Math.min(1.0, (double)(now - startTime) / (millis * 1_000_000L));
                t = t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;

                Vector2 newPos = startPos.add(delta.multiply(t));
                setLayoutX(newPos.x());
                setLayoutY(newPos.y());

                if (t >= 1.0) {
                    originalParent.getChildren().remove(placeholder);
                    stop();
                }
            }
        }.start();
    }

    public void moveShrinkingTo(Vector2 position, StackPane newParent, int millis, double finalScale, int millisBeforeDestruction) {
        Pane placeholder = new Pane();
        placeholder.setPrefWidth(getPrefWidth());
        placeholder.setPrefHeight(getPrefHeight());
        placeholder.setMouseTransparent(true);

        setManaged(false);

        Pane originalParent = (Pane) getParent();
        int originalIndex = originalParent.getChildren().indexOf(this);

        javafx.geometry.Bounds boundsInScene = localToScene(getBoundsInLocal());
        javafx.geometry.Point2D localInNewParent = newParent.sceneToLocal(boundsInScene.getMinX(), boundsInScene.getMinY());

        originalParent.getChildren().set(originalIndex, placeholder);
        newParent.getChildren().add(this);
        toFront();

        setLayoutX(localInNewParent.getX());
        setLayoutY(localInNewParent.getY());

        Vector2 startPos = new Vector2(localInNewParent.getX(), localInNewParent.getY());
        Vector2 delta = position.subtract(startPos);
        double startScaleX = getScaleX();
        double startScaleY = getScaleY();
        final long startTime = System.nanoTime();

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                double t = Math.min(1.0, (double)(now - startTime) / (millis * 1_000_000L));
                double eased = t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;

                Vector2 newPos = startPos.add(delta.multiply(eased));
                setLayoutX(newPos.x());
                setLayoutY(newPos.y());

                setScaleX(startScaleX + (finalScale - startScaleX) * eased);
                setScaleY(startScaleY + (finalScale - startScaleY) * eased);

                if (t >= 1.0) {
                    originalParent.getChildren().remove(placeholder);
                    stop();

                    if (millisBeforeDestruction >= 0) {
                        new AnimationTimer() {
                            final long destroyStart = System.nanoTime();
                            @Override
                            public void handle(long now) {
                                if ((double)(now - destroyStart) / 1_000_000L >= millisBeforeDestruction) {
                                    newParent.getChildren().remove(CardComponent.this);
                                    stop();
                                }
                            }
                        }.start();
                    }
                }
            }
        }.start();
    }

    public void moveToHbox(HBox hbox, StackPane parent, int millis) {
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

        hbox.applyCss();
        hbox.layout();

        Pane hboxSlot = new Pane();
        hboxSlot.setPrefWidth(getPrefWidth());
        hboxSlot.setPrefHeight(getPrefHeight());
        hboxSlot.setVisible(false);
        hboxSlot.setMouseTransparent(true);
        hbox.getChildren().add(hboxSlot);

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
                double t = Math.min(1.0, (double)(now - startTime) / (millis * 1_000_000L));
                double eased = t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;

                Vector2 newPos = startPos.add(delta.multiply(eased));
                setLayoutX(newPos.x());
                setLayoutY(newPos.y());

                if (t >= 1.0) {
                    stop();

                    if (finalPlaceholder != null) {
                        ((Pane) finalPlaceholder.getParent()).getChildren().remove(finalPlaceholder);
                    }

                    int slotIndex = hbox.getChildren().indexOf(hboxSlot);
                    hbox.getChildren().remove(hboxSlot);
                    parent.getChildren().remove(CardComponent.this);
                    setManaged(true);
                    hbox.getChildren().add(slotIndex, CardComponent.this);
                }
            }
        }.start();
    }

    public void destroy() {
        if (getParent() != null) {
            ((Pane) getParent()).getChildren().remove(this);
        }
    }

    public void setCallback(Runnable onLeftClick, Runnable onRightClick) {
        setOnMouseClicked(e -> {
            if(e.getButton() == MouseButton.PRIMARY) {
                if(onLeftClick != null) onLeftClick.run();
            } else if(e.getButton() == MouseButton.SECONDARY) {
                if(onRightClick != null) onRightClick.run();
            }
        });
    }

    public void setLeftClickCallback(Runnable onLeftClick) {
        setOnMouseClicked(e -> {
            if(e.getButton() == MouseButton.PRIMARY) {
                if(onLeftClick != null) onLeftClick.run();
            }
        });
    }

    public void setRightClickCallback(Runnable onRightClick) {
        setOnMouseClicked(e -> {
            if(e.getButton() == MouseButton.SECONDARY) {
                if(onRightClick != null) onRightClick.run();
             }
        });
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

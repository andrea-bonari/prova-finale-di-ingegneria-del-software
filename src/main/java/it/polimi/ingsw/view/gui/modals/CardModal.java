package it.polimi.ingsw.view.gui.modals;

import it.polimi.ingsw.view.gui.boardcomponents.CardComponent;
import it.polimi.ingsw.view.gui.utils.GUICommons;
import it.polimi.ingsw.view.gui.utils.TexturedAsset;
import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.scene.transform.Rotate;

public class CardModal extends HBox {
    private final double MAX_ANGLE = 12.0;
    private final double LERP = 0.14;

    public CardModal(TexturedAsset asset) {
        setBackground(Background.EMPTY);
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(24);
        setPadding(new Insets(18));
        setStyle("-fx-background-color: rgba(0,0,0,0.46); -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255,255,255,0.08); -fx-border-width: 1;");

        CardComponent card = new CardComponent(
                asset.getTexturePaths(),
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

        applyTiltEffect(card);
    }

    private void applyTiltEffect(CardComponent card) {
        Rotate rx = new Rotate(0, Rotate.X_AXIS);
        Rotate ry = new Rotate(0, Rotate.Y_AXIS);
        card.getTransforms().addAll(ry, rx);

        ChangeListener<Number> syncPivot = (obs, old, val) -> {
            double cx = card.getWidth() / 2;
            double cy = card.getHeight() / 2;
            rx.setPivotX(cx);
            rx.setPivotY(cy);
            ry.setPivotX(cx);
            ry.setPivotY(cy);
        };
        card.widthProperty().addListener(syncPivot);
        card.heightProperty().addListener(syncPivot);

        double[] targetRx = {0}, targetRy = {0};
        double[] curRx = {0}, curRy = {0};

        EventHandler<MouseEvent> onMove = e -> {
            Point2D local = card.sceneToLocal(e.getSceneX(), e.getSceneY());
            double nx = Math.max(-1, Math.min(1, (local.getX() - card.getWidth() / 2) / (card.getWidth() / 2)));
            double ny = Math.max(-1, Math.min(1, (local.getY() - card.getHeight() / 2) / (card.getHeight() / 2)));
            targetRy[0] = nx * MAX_ANGLE;
            targetRx[0] = -ny * MAX_ANGLE;
        };

        EventHandler<MouseEvent> onExit = e -> {
            targetRx[0] = 0;
            targetRy[0] = 0;
        };

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                curRx[0] += (targetRx[0] - curRx[0]) * LERP;
                curRy[0] += (targetRy[0] - curRy[0]) * LERP;
                rx.setAngle(curRx[0]);
                ry.setAngle(curRy[0]);
            }
        };
        timer.start();

        // Attach/detach handlers as the card enters/leaves the scene
        card.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.removeEventHandler(MouseEvent.MOUSE_MOVED, onMove);
                oldScene.removeEventHandler(MouseEvent.MOUSE_EXITED, onExit);
            }
            if (newScene != null) {
                newScene.addEventHandler(MouseEvent.MOUSE_MOVED, onMove);
                newScene.addEventHandler(MouseEvent.MOUSE_EXITED, onExit);
            } else {
                timer.stop();
            }
        });
    }
}
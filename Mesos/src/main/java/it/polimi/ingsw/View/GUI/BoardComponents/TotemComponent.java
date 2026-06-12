package it.polimi.ingsw.View.GUI.BoardComponents;

import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import javafx.animation.ScaleTransition;

import java.util.function.Supplier;

import it.polimi.ingsw.View.GUI.Utils.Constants;
import it.polimi.ingsw.View.GUI.Utils.GUICommons;
import it.polimi.ingsw.View.GUI.Utils.Vector2;
import javafx.animation.Animation;
import javafx.animation.AnimationTimer;

public class TotemComponent extends StackPane {
    private static final Vector2 imageAnchor = new Vector2(200, 455);

    private AnimationTimer activeAnimation;
    private final ImageView imageView;
    private ScaleTransition pulseAnimation;
    private final String playerId;
    private final double size;

    public TotemComponent(String imagePath, double size, String playerId, Supplier<Vector2> positionSupplier) {
        this.playerId = playerId;
        this.size = size;
        imageView = new ImageView(new Image(imagePath));

        Constants.TotemSize.multiply(size).setImageViewSize(imageView);

        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        getChildren().add(imageView);
        imageView.toFront();

        // Ugly hack to set the initial position after the scene is fully loaded
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(() -> {
                    Platform.runLater(() -> setAbsolutePosition(positionSupplier.get()));
                });
            }
        });
    }

    public void setAbsolutePosition(Vector2 scenePos) {
        Point2D local = getParent().sceneToLocal(scenePos.x(), scenePos.y());
        Vector2 offset = imageAnchor.multiply(size);
        setLayoutX(local.getX() - offset.x());
        setLayoutY(local.getY() - offset.y());
        setTranslateX(0);
        setTranslateY(0);
    }

    public void MoveTo(Vector2 scenePos, int millis) {
        if (activeAnimation != null) activeAnimation.stop();

        Point2D local = getParent().sceneToLocal(scenePos.x(), scenePos.y());
        Vector2 offset = imageAnchor.multiply(size);
        Vector2 targetPos = new Vector2(local.getX() - offset.x(), local.getY() - offset.y());
        Vector2 startPos = new Vector2(getLayoutX() + getTranslateX(), getLayoutY() + getTranslateY());

        activeAnimation = GUICommons.moveTranslate(
            this, 
            startPos, 
            targetPos, 
            millis, 
            () -> activeAnimation = null
        );
    }

    public void startPulse() {
        pulseAnimation = new ScaleTransition(Duration.millis(900), this);
        pulseAnimation.setFromX(1.0);
        pulseAnimation.setFromY(1.0);
        pulseAnimation.setToY(1.08);
        pulseAnimation.setToX(1.08);
        pulseAnimation.setCycleCount(Animation.INDEFINITE);
        pulseAnimation.setAutoReverse(true);
        pulseAnimation.play();
    }

    public void stopPulse() {
        if (pulseAnimation != null) {
            pulseAnimation.stop();
        }
        setScaleX(1.0);
        setScaleY(1.0);
    }

    public String getPlayerId() {
        return playerId;
    }
}
package it.polimi.ingsw.view.gui.boardcomponents;

import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.util.function.Supplier;

import it.polimi.ingsw.view.gui.utils.Constants;
import it.polimi.ingsw.view.gui.utils.GUICommons;
import it.polimi.ingsw.view.gui.utils.Vector2;
import javafx.animation.AnimationTimer;

public class TotemComponent extends StackPane {
    private static final Vector2 imageAnchor = new Vector2(200, 455);

    private AnimationTimer activeAnimation;
    private final ImageView imageView;
    private final String playerId;
    private final double size;
    private Supplier<Vector2> positionSupplier;

    public TotemComponent(String imagePath, double size, String playerId) {
        this.playerId = playerId;
        this.size = size;
        this.positionSupplier = () -> new Vector2(-1000, -1000); // Start off-screen until position is set
        imageView = new ImageView(new Image(imagePath));

        Constants.TotemSize.multiply(size).setImageViewSize(imageView);

        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        getChildren().add(imageView);
        imageView.toFront();

        // on screen resize, update position to keep it anchored to the correct point
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(() -> {
                    this.getScene().getWindow().widthProperty().addListener((_, oldVal, newVal) -> setAbsolutePosition(this.positionSupplier.get()));
                    this.getScene().getWindow().heightProperty().addListener((_, oldVal, newVal) -> setAbsolutePosition(this.positionSupplier.get()));
                });
            }
        });
    }

    public void setAbsolutePosition(Supplier<Vector2> scenePosSupplier) {
        this.positionSupplier = scenePosSupplier;
        setAbsolutePosition(this.positionSupplier.get());
    }

    public void setAbsolutePosition(Vector2 scenePos) {
        if (activeAnimation != null) activeAnimation.stop();

        Point2D local = getParent().sceneToLocal(scenePos.x(), scenePos.y());
        Vector2 offset = imageAnchor.multiply(size);
        setLayoutX(local.getX() - offset.x());
        setLayoutY(local.getY() - offset.y());
        setTranslateX(0);
        setTranslateY(0);
    }

    public void moveTo(Supplier<Vector2> scenePosSupplier, int millis) {
        this.positionSupplier = scenePosSupplier;
        MoveTo(this.positionSupplier.get(), millis);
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

    public String getPlayerId() {
        return playerId;
    }
}
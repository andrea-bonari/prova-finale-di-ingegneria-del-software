package it.polimi.ingsw.View.GUI.BoardComponents;


import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import javafx.animation.ScaleTransition;

import java.util.function.Supplier;

import it.polimi.ingsw.View.GUI.Utils.Constants;
import it.polimi.ingsw.View.GUI.Utils.Vector2;
import javafx.animation.Animation;
import javafx.animation.AnimationTimer;

public class TotemComponent extends StackPane {
    private static final Vector2 imageAnchor = new Vector2(200, 455).divide(Constants.TotemSize).opposite();

    private final ImageView imageView;
    private ScaleTransition pulseAnimation;
    private final String playerId;

    public TotemComponent(String imagePath, double size, String playerId, Supplier<Vector2> positionSupplier) {
        this.playerId = playerId;
        imageView = new ImageView(new Image(imagePath));

        Constants.TotemSize.multiply(size).setImageViewSize(imageView);

        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        getChildren().add(imageView);
        imageView.toFront();

        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if(newScene != null) {
                Platform.runLater(() -> {
                    setAbsolutePosition(positionSupplier.get());
                });
            }
        });
    }

    public void setAbsolutePosition(Vector2 position) {
        Vector2 currentSize = new Vector2((int) imageView.getFitWidth(), (int) imageView.getFitHeight());
        Vector2 setAnchored = imageAnchor.linearCombination(position, currentSize);

        setLayoutX(setAnchored.x());
        setLayoutY(setAnchored.y());
        setTranslateX(0);
        setTranslateY(0);
    }

    public void MoveTo(Vector2 position, int millis) {
        Vector2 startPos = new Vector2(getLayoutX() + getTranslateX(), getLayoutY() + getTranslateY());
        Vector2 currentSize = new Vector2((int) imageView.getFitWidth(), (int) imageView.getFitHeight());
        Vector2 targetPos = imageAnchor.linearCombination(position, currentSize);
        Vector2 delta = targetPos.subtract(startPos);
        final long startTime = System.nanoTime();

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                double t = Math.min(1.0, (double)(now - startTime) / (millis * 1_000_000L));
                t = t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;

                Vector2 newPos = startPos.add(delta.multiply(t));
                setTranslateX(newPos.x() - getLayoutX());
                setTranslateY(newPos.y() - getLayoutY());

                if (t >= 1.0) stop();
            }
        }.start();
    }

    public void startPulse(){
        pulseAnimation=new ScaleTransition(Duration.millis(900),this);
        pulseAnimation.setFromX(1.0);
        pulseAnimation.setFromY(1.0);
        pulseAnimation.setToY(1.08);
        pulseAnimation.setToX(1.08);
        pulseAnimation.setCycleCount(Animation.INDEFINITE);
        pulseAnimation.setAutoReverse(true);
        pulseAnimation.play();
    }
    public void stopPulse(){
        if(pulseAnimation!=null){
            pulseAnimation.stop();
        }
        setScaleX(1.0);
        setScaleY(1.0);
    }

    public String getPlayerId() {
        return playerId;
    }
}
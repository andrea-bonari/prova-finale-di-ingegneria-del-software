package it.polimi.ingsw.view.gui.screens;

import it.polimi.ingsw.view.gui.utils.GUICommons;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public class IntroScreen extends StackPane implements Screen {
    private final String[] images = {
            GUICommons.resourceUrl("proprietary/ui/cranio_logo.gif"),
            GUICommons.resourceUrl("proprietary/ui/authors.png"),
            GUICommons.resourceUrl("proprietary/ui/title.png")
    };

    private int currentIndex = 0;
    private ImageView imageView;

    private boolean hasFinished = false;

    private FadeTransition fadeIn;
    private PauseTransition wait;
    private FadeTransition fadeOut;

    private Animation currentAnimation;

    public boolean hasFinished() {
        return hasFinished;
    }

    public IntroScreen() {
        setPrefSize(1920, 1080);

        buildLayout();
        playNextImage();
    }

    private void buildLayout() {
        setStyle("-fx-background-color: black;");
        setFocusTraversable(true);

        imageView = GUICommons.build(new ImageView(), img -> {
            img.setFitWidth(500);
            img.setPreserveRatio(true);
            img.setOpacity(0);
            img.setCache(true);
            img.setCacheHint(CacheHint.SPEED);
        });

        getChildren().add(imageView);

        Label skipLabel = GUICommons.build(new Label("Press SPACE to skip"), label -> {
            label.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.3);");
            StackPane.setAlignment(label, Pos.BOTTOM_CENTER);
            StackPane.setMargin(label, new Insets(20));
        });

        getChildren().add(skipLabel);

        // ensure this pane can receive key events for skipping once added to a Scene
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setCursor(Cursor.NONE);
                newScene.addEventHandler(KeyEvent.KEY_PRESSED, e -> {
                    if (e.getCode() == KeyCode.SPACE && !hasFinished) {
                        e.consume();
                        skipCurrent();
                    }
                });
                Platform.runLater(this::requestFocus);
            }
        });
    }

    private void playNextImage() {
        if (currentIndex >= images.length) {
            hasFinished = true;
            return;
        }

        imageView.setImage(new Image(images[currentIndex]));
        imageView.setOpacity(0);

        // create and keep references so skipCurrent() can stop them
        fadeIn = GUICommons.build(new FadeTransition(Duration.seconds(1), imageView), transition -> {
            transition.setFromValue(0);
            transition.setToValue(1);
        });

        wait = new PauseTransition(Duration.seconds(2));

        fadeOut = GUICommons.build(new FadeTransition(Duration.seconds(1), imageView), transition -> {
            transition.setFromValue(1);
            transition.setToValue(0);
        });

        if (currentIndex == images.length - 1) {
            ScaleTransition zoomOut = GUICommons.build(new ScaleTransition(Duration.seconds(5), imageView), transition -> {
                transition.setFromX(1.20);
                transition.setFromY(1.20);
                transition.setToX(1.0);
                transition.setToY(1.0);
                transition.setCycleCount(1);
                transition.setInterpolator(Interpolator.SPLINE(0.0, 0.5, 0.0, 0.8));
            });

            ParallelTransition transition = GUICommons.build(new ParallelTransition(
                            new SequentialTransition(
                                    fadeIn,
                                    new PauseTransition(Duration.seconds(3)),
                                    fadeOut
                            ), zoomOut), trans -> {
                        trans.setOnFinished(_ -> {
                            currentIndex++;
                            playNextImage();
                        });
                    }
            );

            currentAnimation = transition;
            transition.play();
        } else {
            SequentialTransition standardSequence = GUICommons.build(new SequentialTransition(fadeIn, wait, fadeOut), sequence -> {
                sequence.setOnFinished(_ -> {
                    currentIndex++;
                    playNextImage();
                });
            });

            currentAnimation = standardSequence;
            standardSequence.play();
        }
    }

    private void skipCurrent() {
        // stop any running animations and proceed to next image
        if (currentAnimation != null && currentAnimation.getStatus() == Animation.Status.RUNNING)
            currentAnimation.stop();

        currentIndex++;
        playNextImage();
    }
}
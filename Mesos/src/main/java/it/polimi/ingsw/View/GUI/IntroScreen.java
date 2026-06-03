package it.polimi.ingsw.View.GUI;

import javafx.animation.*;
import javafx.application.Platform;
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

public class IntroScreen extends StackPane {
    private final String[] images={
        GUICommons.url("proprietary/ui/cranio_logo.png"),
        GUICommons.url("proprietary/ui/authors.png"),
        GUICommons.url("proprietary/ui/title.png")
    };

    private int currentIndex=0;
    private final ImageView imageView;

    private boolean hasFinished = false;

    private FadeTransition fadeIn;
    private PauseTransition wait;
    private FadeTransition fadeOut;

	private Animation currentAnimation;

    public boolean hasFinished() {
        return hasFinished;
    }

    public IntroScreen() {
        setPrefSize(1920,1080);
        setStyle("-fx-background-color: black;");
        setFocusTraversable(true);
        imageView=new ImageView();
        imageView.setFitWidth(500);
        imageView.setPreserveRatio(true);
        imageView.setOpacity(0);

		imageView.setCache(true);
		imageView.setCacheHint(CacheHint.SPEED);

        getChildren().add(imageView);

		Label skipLabel=new Label("Press SPACE to skip");
		skipLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.3);");

		StackPane.setAlignment(skipLabel, Pos.BOTTOM_CENTER);
		StackPane.setMargin(skipLabel, new javafx.geometry.Insets(20));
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

        playNextImage();
    }

    private void playNextImage() {
        if(currentIndex>= images.length){
            hasFinished = true;
            return;
        }

        imageView.setImage(new Image(images[currentIndex]));
        imageView.setOpacity(0);

        // create and keep references so skipCurrent() can stop them
        fadeIn = new FadeTransition(Duration.seconds(1), imageView);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        wait = new PauseTransition(Duration.seconds(2));

        fadeOut = new FadeTransition(Duration.seconds(1), imageView);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

		if(currentIndex==images.length-1)
		{
			ScaleTransition zoomOut=new ScaleTransition(Duration.seconds(5), imageView);
			zoomOut.setFromX(1.20);
			zoomOut.setFromY(1.20);
			zoomOut.setToX(1.0);
			zoomOut.setToY(1.0);
			zoomOut.setCycleCount(1);
			zoomOut.setInterpolator(Interpolator.SPLINE(0.0, 0.5, 0.0, 0.8));

			ParallelTransition transition=new ParallelTransition(
					new SequentialTransition(
							fadeIn,
							new PauseTransition(Duration.seconds(3)),
							fadeOut),
					zoomOut);

			currentAnimation=transition;
			transition.setOnFinished(_ -> {
				currentIndex++;
				playNextImage();
			});
			transition.play();
		}
		else
		{
			SequentialTransition standardSequence=new SequentialTransition(fadeIn, wait, fadeOut);
			currentAnimation=standardSequence;

			standardSequence.setOnFinished(_ -> {
				currentIndex++;
				playNextImage();
			});
			standardSequence.play();
		}
    }

    private void skipCurrent() {
        // stop any running animations and proceed to next image
        if(currentAnimation!=null && currentAnimation.getStatus()==Animation.Status.RUNNING)
			currentAnimation.stop();

        currentIndex++;
        playNextImage();
    }
}
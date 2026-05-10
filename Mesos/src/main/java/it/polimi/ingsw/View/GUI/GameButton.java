package it.polimi.ingsw.View.GUI;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;

public class GameButton extends Button {

    private final ImageView imageView;
    public GameButton(String path) {
        setPrefWidth(140);
        setPrefHeight(100);
        setStyle("-fx-font-size: 16;"+
                "-fx-background-color: transparent;"+
                "-fx-border-color: transparent;"+
                "-fx-border-width:2;"
        );
        imageView = new ImageView();
        imageView.setFitHeight(70);
        imageView.setFitWidth(180);
        imageView.setPreserveRatio(false);
        Image img = new Image(path);
        imageView.setImage(img);
        setGraphic(imageView);
        setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(120), this);
            st.setToX(0.94);
            st.setToY(0.94);
            st.play();
        });
        setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(120), this);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();

        });
        setOnMousePressed(e -> {
            setScaleX(0.90);
            setScaleY(0.90);
        });
        setOnMouseReleased(e -> {
            setScaleX(0.94);
            setScaleY(0.94);
        });

    }
    public void setOnActionListener(Runnable action){setOnAction(e->action.run());}

}
package it.polimi.ingsw.View.GUI;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class IntroScreen extends StackPane {

    private final Stage stage;
    private final String[] images={
            "file:/C:/Users/alefu/Desktop/MesosIMG/CranioLogo.png",
            "file:/C:/Users/alefu/Desktop/MesosIMG/Name.png",
            "file:/C:/Users/alefu/Desktop/MesosIMG/Title.png"
    };
    private int currentIndex=0;
    private final ImageView imageView;

    public IntroScreen(Stage stage){
        this.stage=stage;

        setPrefSize(1920,1080);
        setStyle("-fx-background-color: black;");
        imageView=new ImageView();
        imageView.setFitWidth(500);
        imageView.setPreserveRatio(true);
        imageView.setOpacity(0);
        getChildren().add(imageView);
        playNextImage();
    }
    private void playNextImage(){
        if(currentIndex>= images.length){
            goToStartScreen();
            return;
        }
        imageView.setImage(new Image(images[currentIndex]));
        imageView.setOpacity(0);
        FadeTransition fadeIn=new FadeTransition(Duration.seconds(1),imageView);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        PauseTransition wait=new PauseTransition(Duration.seconds(3));
        FadeTransition fadeOut=new FadeTransition(Duration.seconds(1),imageView);

        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        fadeIn.setOnFinished(e->wait.play());
        wait.setOnFinished(e->fadeOut.play());
        fadeOut.setOnFinished(e->{
            currentIndex++;
            playNextImage();
        });

        fadeIn.play();

    }
    private void goToStartScreen(){
        StartScreen startScreen=new StartScreen(stage);

        Scene scene=new Scene(startScreen,1500,820);

        stage.setScene(scene);
    }
}
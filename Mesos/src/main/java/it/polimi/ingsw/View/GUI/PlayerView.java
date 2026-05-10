package it.polimi.ingsw.View.GUI;


import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import javafx.animation.ScaleTransition;
import javafx.animation.Animation;

public class PlayerView extends StackPane {
    private ScaleTransition pulseAnimation;
    private final ImageView imageView;

    public PlayerView(double size,String imagePath){
        setPrefSize(size,size);
        setMaxSize(size,size);
        setMinSize(size,size);

        imageView=new ImageView(new Image(imagePath));
        imageView.setFitHeight(size);
        imageView.setFitWidth(size);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        getChildren().add(imageView);
    }

    public void moveInstant(double x,double y){
        setLayoutX(x);
        setLayoutY(y);
        setTranslateX(0);
        setTranslateY(0);
    }
    public void moveAnimated(double x,double y){
        stopPulse();
        double currentY=getLayoutY()+getTranslateY();
        double currentX=getLayoutX()+getTranslateX();

        TranslateTransition transition=new TranslateTransition(Duration.millis(500),this);
        transition.setToX(x-currentX);
        transition.setToY(y-currentY);

        transition.setOnFinished(e->{
            setLayoutY(y);
            setLayoutX(x);
            setTranslateX(0);
            setTranslateY(0);
            startPulse();
        });

        transition.play();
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
}
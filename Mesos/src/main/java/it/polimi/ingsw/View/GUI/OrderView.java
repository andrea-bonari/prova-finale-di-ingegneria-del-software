package it.polimi.ingsw.View.GUI;
import javafx.animation.TranslateTransition;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class OrderView extends Pane {

    private final ImageView background;
    private final List<Circle> points = new ArrayList<>();
    private  PlayerView player;

    public OrderView(double width, double height, int numPoints) {

        if (numPoints < 2 || numPoints > 5) {
            throw new IllegalArgumentException("must have from 2 to 5 points");
        }
        setMinSize(width, height);
        setMaxSize(width, height);
        setPrefSize(width, height);
        background = new ImageView();
        background.setPreserveRatio(false);
        background.setFitHeight(height);
        background.setFitWidth(width);
        setStyle("-fx-border-color:black;"+
                "-fx-border-width: 3;"+
                "-fx-background-color:white;");
        double Xcentr=47;
        double Ystart=35;
        double spacing=45;
        for(int i=0;i<numPoints;i++){
            Circle point=new Circle(8);
            point.setFill(Color.WHITE);
            point.setStroke(Color.BLACK);
            point.setStrokeWidth(3);
            point.setCenterX(Xcentr);
            point.setCenterY(Ystart+(i*spacing));
            points.add(point);
            getChildren().add(point);
        }
        getChildren().add(background);
    }
    public void setImage(String path){
        Image img=new Image(path);
        background.setImage(img);
    }
    public int getNumPoints(){
        return points.size();
    };
    public void showPlayerOnIndex(int index,Color color){
        if(index<0||index>=getNumPoints()){
            throw new IllegalArgumentException("index not valid");
        }
        Circle point=points.get(index);
        double TargetX=point.getCenterX()-10;
        double TargetY=point.getCenterY()-10;
        if(player==null){
            player=new PlayerView(50,"...");
            player.setLayoutX(TargetX);
            player.setLayoutY(TargetY);
            return;
        }
        double currentX=player.getLayoutX();
        double currentY=player.getLayoutY();

        TranslateTransition tt=new TranslateTransition(Duration.millis(400),player);
        tt.setFromX(0);
        tt.setToY(0);
        tt.setToX(TargetX-currentX);
        tt.setToX(TargetY-currentY);
        tt.setOnFinished(e->{
            player.setLayoutX(TargetX);
            player.setLayoutY(TargetY);
            player.setTranslateX(0);
            player.setTranslateY(0);
        });
        tt.play();
    }
    public void removePlayer(){
        if(player!=null){
            getChildren().remove(player);
            player=null;
        }
    }
}
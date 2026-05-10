package it.polimi.ingsw.View.GUI;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
public class PieceView extends Pane {

    private final ImageView background;
    private final Rectangle targetArea;
    private PlayerView pedina;

    public PieceView(double width,double height){
        setPrefSize(width,height);
        setMinSize(width,height);
        setMaxSize(width,height);

        background=new ImageView();
        background.setFitWidth(width);
        background.setFitHeight(height);
        background.setPreserveRatio(false);

        targetArea=new Rectangle(65,40);
        targetArea.setFill(Color.TRANSPARENT);
        targetArea.setStroke(Color.TRANSPARENT);
        targetArea.setStrokeWidth(3);
        targetArea.setLayoutX((width-62)/2);
        targetArea.setLayoutY(50);

        getChildren().addAll(background,targetArea);
    }
    public void setImage(String path){
        background.setImage(new Image(path));
    }
    public void showTarget(){
        targetArea.setStroke(Color.DODGERBLUE);
    }
    public void hideTarget(){
        targetArea.setStroke(Color.TRANSPARENT);
    }
    public double[] getTargetScenePosition(Pane parent){
        double x=getLayoutX()+targetArea.getLayoutX()+targetArea.getWidth()/2-25;
        double y=getLayoutY()+targetArea.getLayoutY()+targetArea.getHeight()/2-25;

        return new double[]{x,y};
    }
    public void setTargetAction(Runnable action){
        targetArea.setOnMouseClicked(e->{
            e.consume();
            action.run();
        });
    }
}
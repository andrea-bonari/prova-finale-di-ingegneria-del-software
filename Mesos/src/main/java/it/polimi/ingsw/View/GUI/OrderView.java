package it.polimi.ingsw.View.GUI;


import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;



import java.util.ArrayList;
import java.util.List;
public class OrderView extends Pane {

    private final ImageView background;
    private final List<Circle> points=new ArrayList<>();
    private PlayerView player;

    public OrderView(double width,double height,int NumPoints) {
        setMinSize(width, height);
        setMaxSize(width, height);
        setPrefSize(width, height);
        background = new ImageView();
        background.setPreserveRatio(false);
        background.setFitHeight(height);
        background.setFitWidth(width);
        setStyle("-fx-border-color:black;"+
                "-fx-border-width: 3;"+
                "-fx-background-color:white;"
        );
        double XCentr = 47;
        double Ystart = 35;
        double spacing = 45;
        for (int i = 0; i < NumPoints; i++) {
            Circle point = new Circle(8);
            point.setStroke(Color.WHITE);
            point.setFill(Color.BLACK);
            point.setStrokeWidth(3);
            point.setCenterX(XCentr);
            point.setCenterY(Ystart + (i * spacing));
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
    }

    public double[] getPointsScenePosition(int index,Pane parent){
        Circle point=points.get(index);

        double localX=point.getCenterX()-25;
        double localY=point.getCenterY()-25;
        double x= getLayoutX()+localX;
        double y=getLayoutY()+localY;

        return new double[]{x,y};
    }

}

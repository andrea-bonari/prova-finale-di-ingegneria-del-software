package it.polimi.ingsw.View.GUI;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class PieceView extends Pane{
    private final ImageView background;
    private final Circle point;
    private PlayerView player;
    public PieceView(double width,double height){
        setMinSize(width,height);
        setMaxSize(width,height);
        setPrefSize(width,height);
        background=new ImageView();
        background.setFitWidth(width);
        background.setFitHeight(height);
        background.setPreserveRatio(false);
        setStyle("-fx-border-color: black;"+
                "-fx-border-width:3;"+
                "-fx-background-color: white;");
        point=new Circle(8);
        point.setFill(Color.WHITE);
        point.setStroke(Color.BLACK);
        point.setStrokeWidth(3);
        point.setCenterY(60);
        point.setCenterX(47);
        getChildren().add(point);
        getChildren().add(background);
    }
    public void setImage(String path){
        Image img=new Image(path);
        background.setImage(img);
    }
    public void showPlayer(Color color){
        if(player==null){
            player=new PlayerView(50,"...");
            getChildren().add(player);
        }
        player.relocate(point.getCenterX()-7,point.getCenterY()-7);
    }
    public void removePlayer(){
        if(player!=null){
            getChildren().remove(player);
            player=null;
        }
    }

}
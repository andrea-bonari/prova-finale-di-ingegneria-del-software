package it.polimi.ingsw.View.GUI;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;

public class DeckView extends StackPane {

    private final ImageView background;
    public DeckView(double width,double height,String text){
        setPrefSize(width,height);
        setMinSize(width,height);
        setMaxSize(width,height);
        setAlignment(Pos.TOP_CENTER);
        background=new ImageView();
        background.setFitWidth(width);
        background.setFitHeight(height);
        background.setPreserveRatio(false);
        setStyle("-fx-border-color: black;"+
                "-fx-border-width: 3;"+
                "-fx-border-radius: 30;"+
                "-fx-background-radius: 30;"+
                "-fx-background-color: white;"
        );
        Label label=new Label(text);
        label.setStyle("-fx-font-size:20;");
        StackPane.setAlignment(label,Pos.TOP_CENTER);
        label.setTranslateY(28);
        getChildren().add(label);
        getChildren().add(background);
    }
    public void setImg(String path){
        Image img=new Image(path);
        background.setImage(img);
    }
}
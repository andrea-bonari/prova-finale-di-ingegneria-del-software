package it.polimi.ingsw.View.GUI;


import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;


public class PlayerView extends StackPane{
    private final ImageView player;
    public PlayerView(double size, String path){
        Image img=new Image(path);
        player=new ImageView(img);
        player.setFitHeight(size);
        player.setFitWidth(size);
        player.setPreserveRatio(true);
        getChildren().add(player);
    }
}

package it.polimi.ingsw.View.GUI;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import java.util.HashMap;
import java.util.Map;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.layout.Pane;
import javafx.util.Duration;


public class ScoreView extends VBox{

    private final Map<String,Label> values=new HashMap<>();
    protected Label PlayerNameLabel;
    protected ImageView avatarImage;
    public ScoreView(String playerName, String avatarPath){
        setPrefSize(220,270);
        setSpacing(8);
        setPadding(new Insets(6));

        setStyle( "-fx-background-color: #5b1f35;" +
                "-fx-border-color: white;" +
                "-fx-border-width: 1;"
        );
        getChildren().add(creteHeader(playerName,avatarPath));
        getChildren().add(createSeparator());
        getChildren().add(createResoureRow(
                new ResourceForScore("Food","file:/C:/Users/alefu/Desktop/MesosIMG/Food.png", 2),
                new ResourceForScore("Characters","file:/C:/Users/alefu/Desktop/MesosIMG/Chars.png", 2),
                new ResourceForScore("DiscountSust","file:/C:/Users/alefu/Desktop/MesosIMG/DiscountSost.png", 2)
        ));
        getChildren().add(createSeparator());
        getChildren().add(createResoureRow(
                new ResourceForScore("SciamanStars","file:/C:/Users/alefu/Desktop/MesosIMG/Stars.png", 2),
                new ResourceForScore("DiscountBuilders","file:/C:/Users/alefu/Desktop/MesosIMG/Hammer.png", 2),
                new ResourceForScore("InventorsIcons","file:/C:/Users/alefu/Desktop/MesosIMG/Hands.png", 2)
        ));
        getChildren().add(createSeparator());
        getChildren().add(createResoureRow(
                new ResourceForScore("Raccs","file:/C:/Users/alefu/Desktop/MesosIMG/Icon1.png", 2),
                new ResourceForScore("Hunters","file:/C:/Users/alefu/Desktop/MesosIMG/HunterIcon.png", 2),
                new ResourceForScore("Builders","file:/C:/Users/alefu/Desktop/MesosIMG/HammerBorder.png", 2)
        ));
        getChildren().add(createSeparator());
        getChildren().add(createResoureRow(
                new ResourceForScore("Sciamans","file:/C:/Users/alefu/Desktop/MesosIMG/Sciamans.png", 2),
                new ResourceForScore("Artist","file:/C:/Users/alefu/Desktop/MesosIMG/HunterPoint.png", 2),
                new ResourceForScore("Inventors","file:/C:/Users/alefu/Desktop/MesosIMG/HandBorder.png", 2)
        ));

    }
    private HBox creteHeader(String playerName,String avatarPath) {
        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        avatarImage = new ImageView(new Image(avatarPath));
        avatarImage.setFitWidth(38);
        avatarImage.setFitHeight(38);
        avatarImage.setPreserveRatio(true);
        VBox nameBox = new VBox(2);
        PlayerNameLabel = new Label(playerName);
        PlayerNameLabel.setStyle("-fx-background-color: #f6d33b;" +
                "-fx-text-fill: black;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 13;" +
                "-fx-padding: 2 6 2 6;" +
                "-fx-background-radius: 3;"
        );
        HBox pointBox = new HBox(4);
        pointBox.setAlignment(Pos.CENTER_LEFT);
        Label points = new Label("0");
        points.setStyle("-fx-text-fill: white;" +
                "-fx-font-size: 15;" +
                "-fx-font-weight: bold;");
        ImageView star = new ImageView(new Image("file:/Users/fumarson/Desktop/MesosIMG/Stars.png"));
        star.setFitWidth(18);
        star.setFitHeight(18);
        star.setPreserveRatio(true);
        pointBox.getChildren().addAll(PlayerNameLabel, pointBox);
        header.getChildren().addAll(avatarImage, nameBox);
        header.getChildren().addAll(avatarImage, nameBox);
        return header;

    }
    private HBox createResoureRow(ResourceForScore... resources){
        HBox row=new HBox(18);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(2,0,2,10));
        for(ResourceForScore resource : resources){
            HBox item=new HBox(6);
            item.setAlignment(Pos.CENTER);
            ImageView icon=new ImageView(new Image(resource.imagePath));
            icon.setFitHeight(32);
            icon.setFitWidth(32);
            icon.setPreserveRatio(true);
            Label value=new Label(String.valueOf(resource.value));
            value.setStyle( "-fx-text-fill: white;" +
                    "-fx-font-size: 16;");
            values.put(resource.key,value);
            item.getChildren().addAll(icon,value);
            item.getChildren().add(item);
        }
        return row;
    }
    private Region createSeparator(){
        Region line=new Region();
        line.setPrefHeight(1);
        line.setStyle( "-fx-background-color: white;");
        return line;
    }
    public void setValue(String key,int value){
        Label label=values.get(key);
        if(label!=null){
            label.setText(String.valueOf(value));
        }
    }
    public int getValue(String key){
        Label label=values.get(key);
        if(label==null)
        {
            return 0;
        }
        return Integer.parseInt(label.getText());
    }
    public void addValue(String key,int amount){
        setValue(key,getValue(key)+amount);
    }
    public void setPlayerName(String name){
        PlayerNameLabel.setText(name);
    }
    public void setAvatarImage(String path){
        avatarImage.setImage(new Image(path));
    }
    private static class ResourceForScore{
        String key;
        String imagePath;
        int value;
        ResourceForScore(String key,String imagePath,int value){
            this.key=key;
            this.imagePath=imagePath;
            this.value=value;
        }
    }
    public void animationScoreUp(String key,int amount){
        Label baseLabel=values.get(key);
        if(baseLabel==null){
            return;
        }
        addValue(key,amount);
        Label floating=new Label("+"+ amount);
        floating.setStyle( "-fx-text-fill: #ffd84d;" +
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;" +
                "-fx-effect: dropshadow(gaussian, black, 4, 0.5, 1, 1);"
        );
        Pane root=(Pane) getParent();
        if(root==null){
            return;
        }
        double x=getLayoutX()+baseLabel.localToParent(baseLabel.getBoundsInLocal()).getMinX()+30;
        double y=getLayoutY()+baseLabel.localToParent(baseLabel.getBoundsInLocal()).getMinY()+30;
        floating.relocate(x,y);
        root.getChildren().add(floating);
        TranslateTransition move=new TranslateTransition(Duration.millis(900),floating);
        move.setToY(-45);
        FadeTransition fade=new FadeTransition(Duration.millis(900),floating);
        fade.setFromValue(1);
        fade.setToValue(0);
        ParallelTransition animation=new ParallelTransition(move,fade);
        animation.setOnFinished(e->root.getChildren().remove(floating));
        animation.play();
    }
}
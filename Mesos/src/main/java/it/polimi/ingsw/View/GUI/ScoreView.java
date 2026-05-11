package it.polimi.ingsw.View.GUI;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;

public class ScoreView extends StackPane{
    private final Label ScoreLabel;
    public ScoreView(String name,double diameter){
        Circle circle=new Circle(diameter/2);
        circle.setStyle("-fx-fill:white;"+
                "-fx-stroke:black;"+
                "-fx-stroke-width:3;");

        Label nameLabel=new Label(name);
        nameLabel.setStyle("-fx-font-size 16;");
        ScoreLabel=new Label("0");
        ScoreLabel.setStyle("-fx-font-size:18; -fx-font-weight:bold;");
        ScoreLabel.setTranslateY(18);
        nameLabel.setTranslateY(-10);
        setAlignment(Pos.CENTER);
        getChildren().addAll(circle,nameLabel,ScoreLabel);
        setPrefSize(diameter,diameter);
    }
}
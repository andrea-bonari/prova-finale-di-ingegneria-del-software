package it.polimi.ingsw.View.GUI;
import javafx.scene.control.Button;

public class GameButton extends Button {

    public GameButton(String Text){
        super(Text);
        setPrefHeight(40);
        setPrefWidth(140);

        setStyle(
                "-fx-font-size: 16;"+
                        "-fx-background-color: white;"+
                        "-fx-border-color: black;"+
                        "-fx-border-width:2;"
        );

    }
    public void setOnActionListener(Runnable action){
        setOnAction(e-> action.run());
    }

}

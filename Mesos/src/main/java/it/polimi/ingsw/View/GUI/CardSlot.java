package it.polimi.ingsw.View.GUI;
import javafx.animation.PauseTransition;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.geometry.Pos;
import javafx.util.Duration;

import javax.swing.*;

public class CardSlot extends StackPane {
    private final ImageView CardImage;
    private boolean selected=false;
    private final Tooltip tooltip;
    private final PauseTransition hoverDelay;
    private final String cardType;

    public CardSlot(double width,double height,String path,String cardType){
        this.cardType=cardType;
        setMinSize(width,height);
        setMaxSize(width,height);
        setPrefSize(width,height);
        setAlignment(Pos.CENTER);
        setPickOnBounds(true);

        setStyle("-fx-border-color: black;"+
                "-fx-border-width: 2.5;"+
                "-fx-border-radius: 20;"+
                "-fx-background-radius: 20;"+
                "-fx-background-color: white;"
        );
        CardImage=new ImageView();
        CardImage.setFitHeight(height-10);
        CardImage.setFitWidth(width-10);
        CardImage.setPreserveRatio(false);
        Image img=new Image(path);
        CardImage.setImage(img);
        CardImage.setMouseTransparent(true);

        getChildren().add(CardImage);
        tooltip=new Tooltip(getDescByType(cardType));
        hoverDelay=new PauseTransition(Duration.seconds(2));
        hoverDelay.setOnFinished(e->{
            setViewOrder(0);
            setScaleX(1.0);
            setScaleY(1.0);
            hoverDelay.stop();
            tooltip.hide();

        });
        applyNormalStyle();
    }

    public void setSelected(boolean selected){
        this.selected=selected;
        if(selected)
            applySelectedStyle();
        else
            applyNormalStyle();

    }
    private void applySelectedStyle(){
        setStyle( "-fx-border-color: black;"+
                "-fx-border-width: 2.5;"+
                "-fx-border-radius: 20;"+
                "-fx-background-radius: 20;"+
                "-fx-background-color: white;"+
                "-fx-effect: dropshadow(gaussian,rgba(30,144,255,0.45),12,0.2,0,0);"
        );
    }
    private void applyNormalStyle(){
        setStyle("-fx-border-color: black;"+
                "-fx-border-width: 2.5;"+
                "-fx-border-radius: 20;"+
                "-fx-background-radius: 20;"+
                "-fx-background-color: white;"
        );
    }
    private String getDescByType(String type){
        return switch(type){
            case "hunter"->"questo e' un hunter";
            default -> "descrizione non disp";

        };
    }
    public String getCardType(){
        return cardType;
    }
    public Image GetCardImage(){return CardImage.getImage();}

}
package it.polimi.ingsw.View.GUI;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.geometry.Pos;

public class CardSlot extends StackPane{
    private final ImageView CardImage;
    private boolean selected=false;

    public CardSlot(double width,double height,String path){
        setMinSize(width,height);
        setMaxSize(width,height);
        setPrefSize(width,height);
        setAlignment(Pos.CENTER);

        setStyle(
                "-fx-border-color: black;"+
                        "-fx-border-width: 2.5;"+
                        "-fx-border-radius: 20;"+
                        "-fx-background-radius: 20;"+
                        "-fx-border-color: white;"
        );
        CardImage=new ImageView();
        CardImage.setFitHeight(width-10);
        CardImage.setFitWidth(height-10);
        CardImage.setPreserveRatio(false);
        Image img=new Image(path);
        CardImage.setImage(img);

        getChildren().add(CardImage);
        applyNormalStyle();

    }
    public void setCardImage(Image img){
        CardImage.setImage(img);
    }
    public Image getCardImage(){
        return CardImage.getImage();
    }
    public void RemoveCardImage(){
        CardImage.setImage(null);
    }
    public boolean isSelected(){
        return selected;
    }
    public void setSelected(boolean selected){
        this.selected=selected;
        if(selected){
            applySelectedStyle();
        }
        else{
            applyNormalStyle();
        }
    }
    private void applyNormalStyle(){
        setStyle(
                "-fx-border-color: black;"+
                        "-fx-border-width: 2.5;"+
                        "-fx-border-radius: 20;"+
                        "-fx-background-radius: 20;"+
                        "-fx-border-color: white;"
        );
    }
    private void applySelectedStyle(){
        setStyle(
                "-fx-border-color: black;"+
                        "-fx-border-width: 2.5;"+
                        "-fx-border-radius: 20;"+
                        "-fx-background-radius: 20;"+
                        "-fx-border-color: white;"+
                        "-fx-effect: dropshadow(gaussian,rgba(30,144,255,0.45),12,0.2,0,0);");
    }
}

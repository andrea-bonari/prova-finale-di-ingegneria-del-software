package it.polimi.ingsw.View.GUI;
import javafx.animation.*;
import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.control.Label;
import javafx.util.Duration;
import javafx.geometry.Insets;
import java.util.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class HandView extends Pane{

    private final Map<String, StackPane> templs=new HashMap();
    private final Map<String,List<CardSlot>> CardType=new HashMap<>();
    private final Map<String,String> typesIm=Map.of(
            "tipo1","file:/C:/Users/alefu/Desktop/MesosIMG/BackHandDef",
            "tipo2","file:/C:/Users/alefu/Desktop/MesosIMG/BackHandDef",
            "tipo3","file:/C:/Users/alefu/Desktop/MesosIMG/BackHandDef",
            "hunter","file:/C:/Users/alefu/Desktop/MesosIMG/BackHandDef",
            "builder","file:/C:/Users/alefu/Desktop/MesosIMG/BackHandDef"
    );
    public HandView(){
        setPrefSize(1250,230);
        setPadding(new Insets(25,15,25,15));
        setStyle( "-fx-border-color: white;" +
                "-fx-border-width: 3;" +
                "-fx-border-radius: 22;" +
                "-fx-background-radius: 22;" +
                "-fx-background-color: rgba(0,0,0,0.15);");
        HBox row=new HBox(22);
        row.setAlignment(Pos.CENTER);
        row.setPrefSize(1180,180);
        row.relocate(35,25);
        for(String type:typesIm.keySet()){
            StackPane templ=createTem(type, typesIm.get(type));
            templs.put(type,templ);
            CardType.put(type,new ArrayList<>());
            row.getChildren().add(templ);
        }
        getChildren().add(row);
    }
    private StackPane createTem(String type,String path){
        StackPane box=new StackPane();
        box.setPrefSize(130,160);
        box.setStyle("-fx-border-color: white;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 16;" +
                "-fx-background-radius: 16;" +
                "-fx-background-color: rgba(255,255,255,0.12);");
        ImageView image=new ImageView(new Image(path));
        image.setFitWidth(130);
        image.setFitHeight(190);
        image.setPreserveRatio(false);
        box.getChildren().add(image);
        box.setOnMouseClicked(e->showCards(type));
        return box;
    }

    public void AnimCard(CardSlot card,Pane board){
        String type=card.getCardType();
        StackPane target=templs.get(type);
        if(target==null){
            return;
        }
        CardType.get(type).add(card);
        double startX=card.localToScene(card.getBoundsInLocal()).getMinX();
        double startY=card.localToScene(card.getBoundsInLocal()).getMinY();
        double endX=localToScene(target.getBoundsInParent()).getMinX();
        double endY=localToScene(target.getBoundsInParent()).getMinY();
        card.setLayoutX(startX);
        card.setLayoutY(startY);
        card.setTranslateY(0);
        card.setTranslateX(0);
        board.getChildren().add(card);
        card.toFront();
        TranslateTransition move=new TranslateTransition(Duration.millis(550),card);
        move.setToX(endX-startX);
        move.setToY(endY-startY);
        move.setInterpolator(Interpolator.EASE_BOTH);
        ScaleTransition scale=new ScaleTransition(Duration.millis(550),card);
        scale.setToX(0.25);
        scale.setToY(0.25);
        FadeTransition fade=new FadeTransition(Duration.millis(550),card);
        ParallelTransition anim=new ParallelTransition(move,scale,fade);
        anim.setOnFinished(e->{
            board.getChildren().remove(card);
            card.setOpacity(1);
            card.setScaleX(1);
            card.setScaleY(1);
            card.setTranslateX(0);
            card.setTranslateY(0);
        });
        anim.play();
    }
    private void showCards(String type){
        List<CardSlot> cards=CardType.get(type);
        Pane overlay=new Pane();
        overlay.setPrefSize(1920,1080);
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.65);");
        overlay.setOpacity(0);
        GridPane grid=new GridPane();
        grid.setHgap(24);
        grid.setVgap(24);
        grid.relocate(520,240);
        if(cards.isEmpty()){
            Label empty=new Label("empty");
            empty.setStyle(  "-fx-text-fill: white;" +
                    "-fx-font-size: 60px;" +
                    "-fx-font-weight: bold;");
            empty.relocate(850,470);
            overlay.getChildren().add(empty);
        }else{
            for (int i=0;i<cards.size();i++){
                CardSlot original=cards.get(i);
                CardSlot copy=new CardSlot(120,190,original.GetCardImage().getUrl(),original.getCardType());
                grid.add(copy,i%5,i/5);
            }
            overlay.getChildren().add(grid);
        }
        Pane root=(Pane)getScene().getRoot();
        root.getChildren().add(overlay);
        overlay.toFront();
        FadeTransition fadeIn=new FadeTransition(Duration.millis(250),overlay);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(0);
        fadeIn.play();
        overlay.setOnMouseClicked(e->{
            FadeTransition fadeOut=new FadeTransition(Duration.millis(250),overlay);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(ev->root.getChildren().remove(overlay));
            fadeOut.play();
        });

    }
}

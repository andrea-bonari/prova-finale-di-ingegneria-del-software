package it.polimi.ingsw.View.GUI;
import javafx.scene.image.Image;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;
import java.util.List;

public class Board extends Pane{
    private final ImageView background;
    private HBox UpperRow;
    private HBox LowerRow;
    private CardSlot selectedCard;
    private GameButton RemoveButton;
    public Board(){
        setPrefSize(1500,820);
        setStyle("-fx-background-color: #efefef;");
        background=new ImageView();
        background.setFitWidth(1500);
        background.setFitHeight(820);
        background.setPreserveRatio(false);
        Image img=new Image("...");
        background.setImage(img);
        getChildren().add(background);
        buildLayout();
    }
    private void buildLayout(){
        UpperRow=new HBox(28);
        UpperRow.setAlignment(Pos.CENTER_LEFT);
        ScrollPane topWrap=new ScrollPane(UpperRow);
        topWrap.setPrefSize(700,180);
        topWrap.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        topWrap.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        topWrap.setPannable(true);
        topWrap.setFitToHeight(true);
        topWrap.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        topWrap.relocate(380,10);

        LowerRow=new HBox(28);
        LowerRow.setAlignment(Pos.CENTER_LEFT);
        ScrollPane bottomWrap=new ScrollPane(LowerRow);
        bottomWrap.setPrefSize(700,180);
        topWrap.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        bottomWrap.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        bottomWrap.setPannable(true);
        bottomWrap.setFitToHeight(true);
        bottomWrap.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        bottomWrap.relocate(340,500);

        DeckView deck=new DeckView(160,260,"");
        deck.setImg("...");
        deck.relocate(180,180);

        OrderView order=new OrderView(160,260,5);
        order.setImage("...");
        order.relocate(360,182);

        PieceView piece1=new PieceView(125,260);
        piece1.setImage("...");
        piece1.relocate(498,182);

        PieceView piece2=new PieceView(125,260);
        piece2.setImage("...");
        piece2.relocate(631,182);

        PieceView piece3=new PieceView(125,260);
        piece3.setImage("...");
        piece3.relocate(764,182);

        PieceView piece4=new PieceView(125,260);
        piece4.setImage("...");
        piece4.relocate(897,182);

        ScoreView HungScore=new ScoreView("",85);
        HungScore.relocate(1280,760);

        ScoreView PrestigeScore= new ScoreView(" ",110);
        HungScore.relocate(1400,760);

        GameController controller=new GameController(order,List.of(piece1,piece2,piece3,piece4));
        GameButton buttonMove=new GameButton("move Player");
        buttonMove.relocate(650,730);
        buttonMove.setOnActionListener(controller::movePlayer);

        GameButton buttonAddUp=new GameButton("addUpper");
        buttonAddUp.relocate(380,730);
        buttonAddUp.setOnActionListener(this::addUpper);

        GameButton buttonAddBottom=new GameButton("addBottom");
        buttonAddBottom.relocate(820,730);
        buttonAddBottom.setOnActionListener(this::addLower);

        RemoveButton=new GameButton("remove Card");
        RemoveButton.relocate(1060,730);
        RemoveButton.setVisible(false);
        RemoveButton.setOnActionListener(this::RemoveSelected);

        getChildren().addAll(
                topWrap,
                bottomWrap,
                deck,
                order,
                piece1,
                piece2,piece3,
                piece4,
                HungScore,
                PrestigeScore,
                buttonMove,
                buttonAddBottom,
                buttonAddUp,
                RemoveButton
        );
    }

    private void selectedCard(CardSlot Card){
        if(selectedCard!=null && selectedCard!=Card)
        {
            selectedCard.setSelected(false);
        }
        selectedCard=Card;
        selectedCard.setSelected(true);
        RemoveButton.setVisible(true);
    }
    private void addUpper(){
        CardSlot CardtoAdd=new CardSlot(100,160,"...");
        double startX=180;
        double startY=180;
        double endX=380+UpperRow.getChildren().size()*128;
        double endY=10;
        CardtoAdd.setLayoutX(startX);
        CardtoAdd.setLayoutY(startY);
        getChildren().add(CardtoAdd);
        TranslateTransition transl=new TranslateTransition(Duration.millis(600),CardtoAdd);
        transl.setToX(endX-startX);
        transl.setToY(endY-startY);
        transl.setOnFinished(e->{
            getChildren().remove(CardtoAdd);
            CardSlot RealCard=new CardSlot(100,160,"...");
            RealCard.setOnMouseClicked(ev->{
                ev.consume();
                selectedCard(RealCard);
            });
            UpperRow.getChildren().add(RealCard);
        });

        transl.play();


    }

    private void addLower(){
        CardSlot CardtoAdd=new CardSlot(100,160,"...");
        double startX=180;
        double startY=180;
        double endX=340+UpperRow.getChildren().size()*128;
        double endY=500;
        CardtoAdd.setLayoutX(startX);
        CardtoAdd.setLayoutY(startY);
        getChildren().add(CardtoAdd);
        TranslateTransition transl=new TranslateTransition(Duration.millis(600),CardtoAdd);
        transl.setToX(endX-startX);
        transl.setToY(endY-startY);
        transl.setOnFinished(e->{
            getChildren().remove(CardtoAdd);
            CardSlot RealCard=new CardSlot(100,160,"...");
            RealCard.setOnMouseClicked(ev->{
                ev.consume();
                selectedCard(RealCard);
            });
            LowerRow.getChildren().add(RealCard);
        });

        transl.play();
    }
    private void RemoveSelected(){
        if(selectedCard==null)
            return;
        if(UpperRow.getChildren().contains(selectedCard)){
            UpperRow.getChildren().remove(selectedCard);
        }else if(LowerRow.getChildren().contains(selectedCard)){
            LowerRow.getChildren().remove(selectedCard);
        }
        selectedCard=null;
        RemoveButton.setVisible(false);
    }

}
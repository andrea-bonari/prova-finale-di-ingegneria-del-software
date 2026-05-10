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

public class Board extends Pane {
    private final ImageView background;
    private HBox UpperRow;
    private HBox LowerRow;
    private CardSlot selectedCard;
    private GameButton RemoveButton;
    private PlayerView player;
    private List<PieceView> pieces;
    private OrderView order;
    public Board(){
        setPrefSize(1920,1080);
        setStyle("-fx-background-color: #efefef;");
        background=new ImageView();
        background.setFitWidth(1500);
        background.setFitHeight(820);
        background.setPreserveRatio(false);
        Image img=new Image("file:/C:/Users/alefu/Desktop/MesosIMG/animated_background.gif");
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
        bottomWrap.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        bottomWrap.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        bottomWrap.setPannable(true);
        bottomWrap.setFitToHeight(true);
        bottomWrap.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        bottomWrap.relocate(340,500);

        DeckView deck=new DeckView(160,260,"");
        deck.setImg("file:/C:/Users/alefu/Desktop/MesosIMG/BackEra1.png");
        deck.relocate(200,210);

        OrderView order=new OrderView(160,260,5);
        order.setImage("file:/C:/Users/alefu/Desktop/MesosIMG/Order.png");
        order.relocate(400,210);

        PieceView piece1=new PieceView(160,260);
        piece1.setImage("file:/C:/Users/alefu/Desktop/MesosIMG/Piece1.png");
        piece1.relocate(575,210);

        PieceView piece2=new PieceView(160,260);
        piece2.setImage("file:/C:/Users/alefu/Desktop/MesosIMG/Piece2.png");
        piece2.relocate(750,210);

        PieceView piece3=new PieceView(160,260);
        piece3.setImage("file:/C:/Users/alefu/Desktop/MesosIMG/Piece3.png");
        piece3.relocate(925,210);

        PieceView piece4=new PieceView(160,260);
        piece4.setImage("file:/C:/Users/alefu/Desktop/MesosIMG/Piece4.png");
        piece4.relocate(1100,210);

        this.order=order;
        this.pieces=List.of(piece1,piece2,piece3,piece4);

        player=new PlayerView(
                50,
                "file:/C:/Users/alefu/Desktop/MesosIMG/Pedina.png"
        );

        movePlayerToOrderPoint(0,false);
        player.startPulse();

        player.setOnMouseClicked(h->{
            h.consume();
            showPieceTargets();
        });

        GameButton buttonAddUp=new GameButton("file:/C:/Users/alefu/Desktop/MesosIMG/ButtonAddUp.png");
        buttonAddUp.relocate(380,730);
        buttonAddUp.setOnActionListener(this::addUpper);

        GameButton buttonAddBottom=new GameButton("file:/C:/Users/alefu/Desktop/MesosIMG/ButtonAddLow.png");
        buttonAddBottom.relocate(590,730);
        buttonAddBottom.setOnActionListener(this::addLower);

        RemoveButton=new GameButton("file:/C:/Users/alefu/Desktop/MesosIMG/ButtonRemove.png");
        RemoveButton.relocate(1060,730);
        RemoveButton.setVisible(false);
        RemoveButton.setOnActionListener(this::RemoveSelected);
        piece1.setTargetAction(()->movePlayerToPieceByClick(piece1));
        piece2.setTargetAction(()->movePlayerToPieceByClick(piece2));
        piece3.setTargetAction(()->movePlayerToPieceByClick(piece3));
        piece4.setTargetAction(()->movePlayerToPieceByClick(piece4));

        getChildren().addAll(
                topWrap,
                bottomWrap,
                deck,
                order,
                piece1,
                piece2,
                piece3,
                piece4,
                buttonAddBottom,
                buttonAddUp,
                RemoveButton,
                player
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
        CardSlot CardtoAdd=new CardSlot(100,160,"file:/C:/Users/alefu/Desktop/MesosIMG/Hunter.png","hunter");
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
            CardSlot RealCard=new CardSlot(100,160,"file:/C:/Users/alefu/Desktop/MesosIMG/Hunter.png","hunter");
            RealCard.setOnMouseClicked(ev->{
                ev.consume();
                selectedCard(RealCard);
            });
            UpperRow.getChildren().add(RealCard);
        });

        transl.play();


    }

    private void addLower(){
        CardSlot CardtoAdd=new CardSlot(100,160,"file:/C:/Users/alefu/Desktop/MesosIMG/Hunter.png","hunter");
        double startX=180;
        double startY=180;
        double endX=340+LowerRow.getChildren().size()*128;
        double endY=500;
        CardtoAdd.setLayoutX(startX);
        CardtoAdd.setLayoutY(startY);
        getChildren().add(CardtoAdd);
        TranslateTransition transl=new TranslateTransition(Duration.millis(600),CardtoAdd);
        transl.setToX(endX-startX);
        transl.setToY(endY-startY);
        transl.setOnFinished(e->{
            getChildren().remove(CardtoAdd);
            CardSlot RealCard=new CardSlot(100,160,"file:/C:/Users/alefu/Desktop/MesosIMG/Hunter.png","hunter");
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
    private int playerPosition=0;

    private void movePlayerForward(){
        playerPosition++;

        int totalPosition=order.getNumPoints()+pieces.size();

        if(playerPosition>=totalPosition){
            playerPosition=0;
        }

        moveplayerToCurrentPositon(true);
    }

    private void moveplayerToCurrentPositon(boolean animated){
        int orderPoints=order.getNumPoints();

        if(playerPosition<orderPoints){
            movePlayerToOrderPoint(playerPosition,animated);
        }else{
            int pieceIndex=playerPosition-orderPoints;
            movePlayerToPiece(pieceIndex,animated);
        }
    }

    private void movePlayerToOrderPoint(int index,boolean animated){
        double[] pos=order.getPointsScenePosition(index,this);

        if(animated){
            player.moveAnimated(pos[0],pos[1]);
        }else{
            player.moveInstant(pos[0],pos[1]);
        }
    }

    private void movePlayerToPiece(int index,boolean animated){
        PieceView piece=pieces.get(index);
        double[] pos=piece.getTargetScenePosition(this);

        if(animated){
            player.moveAnimated(pos[0],pos[1]);
        }else{
            player.moveInstant(pos[0],pos[1]);
        }
    }

    private void showPieceTargets(){
        for(PieceView piece : pieces){
            piece.showTarget();
        }
    }

    private void hidePieceTargets(){
        for(PieceView piece : pieces){
            piece.hideTarget();
        }
    }

    private void movePlayerToPieceByClick(PieceView piece){
        int index=pieces.indexOf(piece);

        if(index==-1){
            return;
        }

        playerPosition=order.getNumPoints()+index;
        movePlayerToPiece(index,true);
        hidePieceTargets();
    }





}
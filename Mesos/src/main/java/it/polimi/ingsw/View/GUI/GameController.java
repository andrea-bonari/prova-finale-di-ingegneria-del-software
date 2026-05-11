package it.polimi.ingsw.View.GUI;

import java.util.List;
import javafx.scene.paint.Color;

public class GameController {
    private final List<PieceView> piece;
    private final OrderView Order;
    private final Color playerColor=Color.BLACK;

    private int position=0;
    private final int FullLenght;
    public GameController(OrderView Order,List<PieceView> piece){
        this.Order=Order;
        this.piece=piece;
        this.FullLenght=Order.getNumPoints()+piece.size();

        updateView();
    }
    public void movePlayer(){
        position++;
        if(position>=FullLenght){
            position=0;
        }
        updateView();
    }
    private void updateView(){
        Order.removePlayer();
        for(PieceView piecetmp : piece){
            piecetmp.removePlayer();
        }
        int PlaceOrder=Order.getNumPoints();
        if(position<PlaceOrder){
            Order.showPlayerOnIndex(position,playerColor);
        }
        else
        {
            int IndexTmp= position-PlaceOrder;
            piece.get(IndexTmp).showPlayer(playerColor);
        }
    }


}

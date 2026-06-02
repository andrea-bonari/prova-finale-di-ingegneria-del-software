package it.polimi.ingsw.View.GUI;

import it.polimi.ingsw.View.GUI.BoardComponents.CardComponent;
import it.polimi.ingsw.View.GUI.Utils.Constants;
import it.polimi.ingsw.View.GUI.Utils.Vector2;
import javafx.scene.Cursor;
import javafx.scene.layout.Pane;

public class PieceView extends CardComponent {
    private static final int centerY = 280;

    private Vector2 topLeft;
    private Vector2 bottomRight;
    private Vector2 centerPoint;

    private final Pane highlight;

    public PieceView(String imagePath, double size) {
        super(imagePath, size, false);

        int centerX = switch(imagePath.charAt(imagePath.length() - 5)) {
            case 'a' -> 340;
            case 'b' -> 315;
            case 'c' -> 290;
            case 'd' -> 325;
            case 'e' -> 340;
            case 'f' -> 325;
            case 'g' -> 315;
            default -> throw new IllegalArgumentException("Invalid image path: " + imagePath);
        };

        centerPoint = new Vector2(centerX, centerY);
        topLeft = centerPoint.add(new Vector2(-130, -80));
        bottomRight = centerPoint.add(new Vector2(130, 80));

        highlight = new Pane();
        highlight.setStyle("-fx-border-color: blue; -fx-border-width: 2px; -fx-background-color: rgba(0, 0, 255, 0.2);");
        highlight.setLayoutX(topLeft.normalizeTo(Constants.TurnOrderCardSize, getSize()).x());
        highlight.setLayoutY(topLeft.normalizeTo(Constants.TurnOrderCardSize, getSize()).y());
        highlight.setPrefWidth(bottomRight.normalizeTo(Constants.TurnOrderCardSize, getSize()).x() - topLeft.normalizeTo(Constants.TurnOrderCardSize, getSize()).x());
        highlight.setPrefHeight(bottomRight.normalizeTo(Constants.TurnOrderCardSize, getSize()).y() - topLeft.normalizeTo(Constants.TurnOrderCardSize, getSize()).y());
        highlight.setCursor(Cursor.HAND);
        highlight.setVisible(false);

        getChildren().add(highlight);
    }

    public boolean isInOfferArea(Vector2 point) {
        Vector2 cardPosition = new Vector2((int) getLayoutX(), (int) getLayoutY());

        return point.isWithin(
            topLeft.normalizeTo(Constants.TurnOrderCardSize, getSize()).add(cardPosition),
            bottomRight.normalizeTo(Constants.TurnOrderCardSize, getSize()).add(cardPosition)
        );
    }

    public Vector2 getCenter() {
        Vector2 cardPosition = new Vector2((int) getLayoutX(), (int) getLayoutY());
        return centerPoint.normalizeTo(Constants.TurnOrderCardSize, getSize()).add(cardPosition);
    }

    public void setHighlighted(boolean highlighted) {
        highlight.setVisible(highlighted);
    }
}
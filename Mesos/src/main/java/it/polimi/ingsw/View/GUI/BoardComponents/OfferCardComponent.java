package it.polimi.ingsw.View.GUI.BoardComponents;

import java.util.function.Consumer;

import it.polimi.ingsw.View.GUI.Utils.Constants;
import it.polimi.ingsw.View.GUI.Utils.GUICommons;
import it.polimi.ingsw.View.GUI.Utils.Vector2;
import javafx.scene.Cursor;
import javafx.scene.layout.Pane;

public class OfferCardComponent extends CardComponent {
    private static final int centerY = 280;

    private Vector2 topLeft;
    private Vector2 bottomRight;
    private Vector2 centerPoint;
    private char offerCardId;
    private String occupant;

    private final Pane highlight;

    public OfferCardComponent(String imagePath, double size, char id, Consumer<Character> onCardClick) {
        super(imagePath, size, false);
        this.offerCardId = id;

        int centerX = switch(Character.toLowerCase(id)) {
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

        highlight = GUICommons.build(new Pane(), p -> {
            p.setStyle("-fx-border-color: blue; -fx-border-width: 2px; -fx-background-color: rgba(0, 0, 255, 0.2);");
            p.setLayoutX(topLeft.normalizeTo(Constants.TurnOrderCardSize, getSize()).x());
            p.setLayoutY(topLeft.normalizeTo(Constants.TurnOrderCardSize, getSize()).y());
            p.setPrefWidth(bottomRight.normalizeTo(Constants.TurnOrderCardSize, getSize()).x() - topLeft.normalizeTo(Constants.TurnOrderCardSize, getSize()).x());
            p.setPrefHeight(bottomRight.normalizeTo(Constants.TurnOrderCardSize, getSize()).y() - topLeft.normalizeTo(Constants.TurnOrderCardSize, getSize()).y());
            p.setCursor(Cursor.HAND);
            p.setVisible(false);
            p.setOnMouseClicked(e -> onCardClick.accept(id));
        });

        getChildren().add(highlight);
    }

    public Vector2 getCenter() {
        Vector2 cardPosition = new Vector2((int) getLayoutX(), (int) getLayoutY());
        return centerPoint.normalizeTo(Constants.TurnOrderCardSize, getSize()).add(cardPosition);
    }

    public void setHighlighted(boolean highlighted) {
        highlight.setVisible(highlighted);
    }

    public char getOfferCardId() {
        return offerCardId;
    }

    public String getOccupant() {
        return occupant;
    }

    public void setOccupant(String occupant) {
        this.occupant = occupant;
    }
}
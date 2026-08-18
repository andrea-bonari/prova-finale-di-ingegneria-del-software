package it.polimi.ingsw.View.GUI.BoardComponents;

import java.util.HashMap;

import it.polimi.ingsw.DTOs.PlayerDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.View.GUI.Modals.Modal;
import it.polimi.ingsw.View.GUI.Modals.PlayerViewModal;
import it.polimi.ingsw.View.GUI.Utils.GUICommons;
import it.polimi.ingsw.View.GUI.Utils.Vector2;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PlayerComponent extends HBox {
    private PlayerDTO playerDTO;
    private PointIndicatorComponent pointIndicator;
    private Label nameLabel;
    private final HashMap<String, Card> cards;

    public PlayerComponent(PlayerDTO playerDTO, HashMap<String, Card> cards) {
        this.playerDTO = playerDTO;
        this.cards = cards;
        buildLayout();
    }

    private void buildLayout() {
        HBox nameBox = new HBox();
        nameBox.setAlignment(Pos.CENTER_LEFT);
        nameLabel = new Label(playerDTO.nickname());
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        nameLabel.setStyle("-fx-text-fill: white;");

        nameLabel.setOnMouseEntered(e -> {
            nameLabel.setScaleX(1.1);
            nameLabel.setScaleY(1.1);
            nameLabel.setStyle("-fx-text-fill: lightgray;");
        });

        nameLabel.setOnMouseExited(e -> {
            nameLabel.setScaleX(1.0);
            nameLabel.setScaleY(1.0);
            nameLabel.setStyle("-fx-text-fill: white;");
        });

        nameLabel.setOnMouseClicked(_ -> Modal.show(this, new PlayerViewModal(playerDTO.tribe(), cards)));

        nameBox.getChildren().add(nameLabel);

        pointIndicator = new PointIndicatorComponent(playerDTO.food(), playerDTO.prestige(), 50, 16);

        HBox pointsBox = new HBox();
        pointsBox.setAlignment(Pos.CENTER_LEFT);
        pointsBox.getChildren().add(pointIndicator);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        setAlignment(Pos.CENTER_LEFT);
        setSpacing(20);
        getChildren().addAll(nameBox, spacer, pointsBox);
    }

    public void update(PlayerDTO playerDTO) {
        this.playerDTO = playerDTO;
        this.pointIndicator.update(playerDTO.food(), playerDTO.prestige());
    }

    public String getPlayerId() {
        return playerDTO.id();
    }

    public Vector2 getAbsolutePosition() {
        return GUICommons.getAbsoluteLocation(nameLabel).add(new Vector2(nameLabel.getWidth() / 2, nameLabel.getHeight() / 2));
    }
}

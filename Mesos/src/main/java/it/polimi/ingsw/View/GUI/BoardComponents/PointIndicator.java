package it.polimi.ingsw.View.GUI.BoardComponents;

import it.polimi.ingsw.View.GUI.GUICommons;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;

public class PointIndicator extends HBox {
    private Label foodLabel;
    private Label prestigeLabel;

    public PointIndicator(int food, int prestige, int sizeY, int fontSize) {
        setPrefHeight(sizeY);
        buildLayout(sizeY, fontSize);
        update(food, prestige);
    }

    private void buildLayout(int sizeY, int fontSize) {
        setAlignment(Pos.CENTER_LEFT);

        HBox foodPane = new HBox();
        foodPane.setAlignment(Pos.CENTER_LEFT);
        foodPane.setSpacing(5);

        ImageView foodIcon = new ImageView(GUICommons.url("/proprietary/symbols/food.png"));
        foodIcon.setFitHeight(sizeY);
        foodIcon.setFitWidth(sizeY);

        foodLabel = new Label("0");
        foodLabel.setFont(Font.font("STFTTRed", fontSize + 8));
        foodLabel.setAlignment(Pos.CENTER);
        foodLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");

        foodPane.getChildren().addAll(foodIcon, foodLabel);

        ImageView prestigeIcon = new ImageView(GUICommons.url("/proprietary/symbols/prestige.png"));
        prestigeIcon.setFitHeight(sizeY);
        prestigeIcon.setFitWidth(sizeY);
        prestigeLabel = new Label("0");
        StackPane prestigePane = new StackPane(prestigeIcon, prestigeLabel);

        prestigeLabel.setFont(Font.font("STFTTRed", fontSize));
        prestigeLabel.setTranslateY(-sizeY * 0.15);


        prestigeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");
        prestigeLabel.setAlignment(Pos.CENTER);
        

        getChildren().addAll(foodPane, prestigePane);
        setSpacing(15);
    }

    public void update(int food, int prestige) {
        foodLabel.setText(String.valueOf(food));
        prestigeLabel.setText(String.valueOf(prestige));
    }
}

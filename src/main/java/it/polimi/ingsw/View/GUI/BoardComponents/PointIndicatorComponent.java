package it.polimi.ingsw.View.GUI.BoardComponents;

import it.polimi.ingsw.View.GUI.Utils.GUICommons;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

public class PointIndicatorComponent extends HBox {
    private Label foodLabel;
    private Label prestigeLabel;

    public PointIndicatorComponent(int food, int prestige, int sizeY, int fontSize) {
        super(15);
        setPrefHeight(sizeY);
        buildLayout(sizeY, fontSize);
        update(food, prestige);
    }

    private void buildLayout(int sizeY, int fontSize) {
        setAlignment(Pos.CENTER);

        HBox foodPane = GUICommons.build(new HBox(), box -> {
            box.setAlignment(Pos.CENTER_LEFT);
            box.setSpacing(5);
        });

        ImageView foodIcon = GUICommons.build(new ImageView(GUICommons.resourceUrl("proprietary/symbols/food.png")), img -> {
            img.setFitHeight(sizeY);
            img.setFitWidth(sizeY);
        });

        foodLabel = GUICommons.build(new Label("0"), label -> {
            label.setAlignment(Pos.CENTER);
            label.setStyle("-fx-text-fill: white; -fx-font-size: %dpx; -fx-font-family: 'TOXJJL+ChristmasChalk';".formatted(fontSize + 8));
        });

        foodPane.getChildren().addAll(foodIcon, foodLabel);

        ImageView prestigeIcon = GUICommons.build(new ImageView(GUICommons.resourceUrl("proprietary/symbols/prestige.png")), img -> {
            img.setFitHeight(sizeY);
            img.setFitWidth(sizeY);
        });

        prestigeLabel = GUICommons.build(new Label("0"), label -> {
            label.setStyle("-fx-text-fill: white; -fx-font-size: %dpx; -fx-font-family: 'TOXJJL+ChristmasChalk';".formatted(fontSize));
            label.setAlignment(Pos.CENTER);
            label.setTranslateY(-sizeY * 0.15);
        });

        StackPane prestigePane = new StackPane(prestigeIcon, prestigeLabel);

        getChildren().addAll(foodPane, prestigePane);
    }

    public void update(int food, int prestige) {
        foodLabel.setText(String.valueOf(food));
        prestigeLabel.setText(String.valueOf(prestige));
    }
}
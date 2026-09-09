package it.polimi.ingsw.view.gui.modals;

import it.polimi.ingsw.view.gui.utils.GUICommons;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class MessageModal extends VBox {
    public MessageModal(String title, String errorMessage) {
        super(10);
        setPadding(new Insets(18));
        setMaxWidth(400);
        setPrefWidth(400);

        setPrefHeight(VBox.USE_COMPUTED_SIZE);
        setMaxHeight(200);

        setStyle("-fx-background-color: rgba(0,0,0,0.46); -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255,255,255,0.08); -fx-border-width: 1;");

        Label errorLabel = new Label(errorMessage);
        errorLabel.setWrapText(true);
        errorLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-family: 'SFTTR'; -fx-font-weight: bold;");
        this.getChildren().addAll(
                GUICommons.createTitle(title),
                errorLabel
        );
    }
}

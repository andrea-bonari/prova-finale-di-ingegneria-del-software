package it.polimi.ingsw.View.GUI;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public class GUICommons {
    public static ImageView createBackground(String imageName, double width, double height) {
        ImageView background = new ImageView();
        background.setFitWidth(width);
        background.setFitHeight(height);
        background.setPreserveRatio(false);
        background.setImage(new Image(GuiAssets.url(imageName)));
        return background;
    }

    public static TextField createTextField(String prompt, double width) {
        TextField textField = new TextField();
        textField.setPromptText(prompt);
        textField.setPrefWidth(width);
        // color
        textField.setStyle("-fx-text-fill: white; -fx-background-color: black; -fx-font-size: 16px; -fx-border-radius: 10px; -fx-padding: 5px; -fx-text-alignment: center; -fx-background-radius: 10px; -fx-border-color: black; -fx-border-width: 1px; -fx-alignment: center; -fx-font-family: 'kranky'; -fx-font-weight: bold;");
        return textField;
    }

    public static Scene createScene(Pane root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(GuiAssets.url("fonts.css"));
        return scene;
    }

    // varang nodes
    public static void makeGuiResponsive(Pane root, Node... nodes) {
        root.widthProperty().addListener((obs, oldVal, newVal) -> {
            for (Node node : nodes) {
                if (node instanceof ImageView) {
                    ((ImageView) node).setFitWidth(newVal.doubleValue());
                }
            }
        });

        root.heightProperty().addListener((obs, oldVal, newVal) -> {
            for (Node node : nodes) {
                if (node instanceof ImageView) {
                    ((ImageView) node).setFitHeight(newVal.doubleValue());
                }
            }
        });
    }
}

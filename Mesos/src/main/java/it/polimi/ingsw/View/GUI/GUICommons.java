package it.polimi.ingsw.View.GUI;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.function.Consumer;

import it.polimi.ingsw.View.GUI.Utils.Vector2;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public final class GUICommons {
    private GUICommons() { }

    public static String url(String fileName) {
        return Objects.requireNonNull(GUICommons.class.getResource("/gui/" + fileName), "Missing GUI asset: " + fileName)
                .toExternalForm();
    }

    public static String url(String fileName, Object... args) {
        return url(String.format(fileName, args));
    }

    public static ImageView createBackground(String imageName, double width, double height) {
        ImageView background = new ImageView();
        background.setFitWidth(width);
        background.setFitHeight(height);
        background.setPreserveRatio(false);
        background.setImage(new Image(GUICommons.url(imageName)));
        return background;
    }

    public static TextField createTextField(String prompt, double width) {
        TextField textField = new TextField();
        textField.setPromptText(prompt);
        textField.setPrefWidth(width);
        textField.setStyle("-fx-text-fill: white; -fx-background-color: black; -fx-font-size: 16px; -fx-border-radius: 10px; -fx-padding: 5px; -fx-text-alignment: center; -fx-background-radius: 10px; -fx-border-color: black; -fx-border-width: 1px; -fx-alignment: center; -fx-font-family: 'SFTTR'; -fx-font-weight: bold;");
        return textField;
    }

    public static Scene createScene(Pane root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(GUICommons.url("fonts.css"));
        return scene;
    }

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

    public static Button createActionButton(String text) {
        Button button = new Button(text);
        button.setPrefHeight(44);
        button.setStyle("-fx-background-color: rgba(0, 0, 0, 0.75); -fx-text-fill: white; -fx-font-size: 16px; -fx-font-family: 'SFTTR'; -fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255, 255, 255, 0.2); -fx-border-width: 1;");
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: rgba(255, 255, 255, 0.15); -fx-text-fill: white; -fx-font-size: 16px; -fx-font-family: 'SFTTR'; -fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255, 255, 255, 0.4); -fx-border-width: 1;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: rgba(0, 0, 0, 0.75); -fx-text-fill: white; -fx-font-size: 16px; -fx-font-family: 'SFTTR'; -fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255, 255, 255, 0.2); -fx-border-width: 1;"));
        return button;
    }

    public static TextFlow parseRichText(String input) {
        List<Text> nodes = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\*\\*(.*?)\\*\\*|__(.*?)__|([^*_]+|[*_])");
        Matcher matcher = pattern.matcher(input);

        while (matcher.find()) {
            Text text;
            if (matcher.group(1) != null) {
                text = new Text(matcher.group(1));
                text.setFont(Font.font("System", FontWeight.BOLD, FontPosture.REGULAR, 13.0));
            } else if (matcher.group(2) != null) {
                text = new Text(matcher.group(2));
                text.setFont(Font.font("System", FontWeight.NORMAL, FontPosture.ITALIC, 13.0));
            } else {
                text = new Text(matcher.group(3));
                text.setFont(Font.font("System", FontWeight.NORMAL, FontPosture.REGULAR, 13.0));
            }
            nodes.add(text);
        }

        TextFlow flow = new TextFlow();
        flow.getChildren().addAll(nodes);
        return flow;
    }

    public static void debugPoint(Pane parent, Vector2 pos, Color color) {
        javafx.scene.shape.Circle debugPoint = new javafx.scene.shape.Circle(5);
        debugPoint.setFill(color);
        debugPoint.setLayoutX(pos.x() - 5);
        debugPoint.setLayoutY(pos.y() - 5);
        debugPoint.toFront();
        parent.getChildren().add(debugPoint);
    }

    public static Vector2 getAbsoluteLocation(Node node) {
        Bounds bounds = node.localToScene(node.getBoundsInLocal());
        return new Vector2(
            bounds.getMinX(),
            bounds.getMinY()
        );
    }

    public static <T> T build(T obj, Consumer<T> builder) {
        builder.accept(obj);
        return obj;
    }
}

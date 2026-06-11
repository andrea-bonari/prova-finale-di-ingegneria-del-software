package it.polimi.ingsw.View.GUI.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.function.Consumer;

import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public final class GUICommons {
    private GUICommons() { }

    public static String resourceUrl(String fileName) {
        return Objects.requireNonNull(GUICommons.class.getResource("/gui/" + fileName), "Missing GUI asset: " + fileName)
                .toExternalForm();
    }

    public static String resourceUrl(String fileName, Object... args) {
        return resourceUrl(String.format(fileName, args));
    }

    public static <T> T build(T obj, Consumer<T> builder) {
        builder.accept(obj);
        return obj;
    }

    public static ImageView createBackground(String imageName, double width, double height) {
        return build(new ImageView(), img -> {
            img.setFitWidth(width);
            img.setFitHeight(height);
            img.setPreserveRatio(false);
            img.setImage(new Image(resourceUrl(imageName)));
        });
    }

    public static TextField createTextField(String prompt, double width) {
        return build(new TextField(), textField -> {
            textField.setPromptText(prompt);
            textField.setPrefWidth(width);
            textField.setStyle("-fx-text-fill: white; -fx-background-color: black; -fx-font-size: 16px; -fx-border-radius: 10px; -fx-padding: 5px; -fx-text-alignment: center; -fx-background-radius: 10px; -fx-border-color: black; -fx-border-width: 1px; -fx-alignment: center; -fx-font-family: 'SFTTR'; -fx-font-weight: bold;");
        });
    }

    public static Scene createScene(Pane root, double width, double height) {
        return build(new Scene(root, width, height), scene -> {
            scene.getStylesheets().add(resourceUrl("fonts.css"));
        });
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
        return build(new Button(text), button -> {
            button.setPrefHeight(44);
            button.setStyle("-fx-background-color: rgba(0, 0, 0, 0.75); -fx-text-fill: white; -fx-font-size: 16px; -fx-font-family: 'SFTTR'; -fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255, 255, 255, 0.2); -fx-border-width: 1;");
            button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: rgba(255, 255, 255, 0.15); -fx-text-fill: white; -fx-font-size: 16px; -fx-font-family: 'SFTTR'; -fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255, 255, 255, 0.4); -fx-border-width: 1;"));
            button.setOnMouseExited(e -> button.setStyle("-fx-background-color: rgba(0, 0, 0, 0.75); -fx-text-fill: white; -fx-font-size: 16px; -fx-font-family: 'SFTTR'; -fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255, 255, 255, 0.2); -fx-border-width: 1;"));
        });
    }

    public static Label createTitle(String text) {
		return GUICommons.build(new Label(text), label -> {
			label.setStyle("-fx-text-fill: white; -fx-font-size: 30px; -fx-font-family: 'kranky'; -fx-font-weight: bold;");
		});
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
        Circle debugPoint = build(new Circle(5), point -> {
            point.setFill(color);
            point.setLayoutX(pos.x() - 5);
            point.setLayoutY(pos.y() - 5);
            point.toFront();
        });

        parent.getChildren().add(debugPoint);
    }

    public static Vector2 getAbsoluteLocation(Node node) {
        Bounds bounds = node.localToScene(node.getBoundsInLocal());
        return new Vector2(
            bounds.getMinX(),
            bounds.getMinY()
        );
    }
}

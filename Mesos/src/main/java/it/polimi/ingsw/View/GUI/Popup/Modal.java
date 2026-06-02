package it.polimi.ingsw.View.GUI.Popup;

import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public final class Modal {
    private Modal() { }

    public static void show(Node base, Node content) {
        show(base, content, null);
    }

    public static void show(Node base, Node content, Runnable onClose) {
        Stage stage = (Stage) base.getScene().getWindow();
        StackPane root = (StackPane) stage.getScene().getRoot();

        StackPane overlay = buildOverlay(root);
        overlay.getChildren().add(content);
        StackPane.setAlignment(content, Pos.CENTER);

        overlay.setOnMouseClicked(e -> {
            if (e.getTarget() == overlay) dismiss(root, overlay, onClose);
        });
        stage.getScene().setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) dismiss(root, overlay, onClose);
        });

        root.getChildren().add(overlay);
        overlay.toFront();
        fadeIn(overlay);
    }

    private static StackPane buildOverlay(StackPane root) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.55);");
        overlay.prefWidthProperty().bind(root.widthProperty());
        overlay.prefHeightProperty().bind(root.heightProperty());
        return overlay;
    }

    private static void dismiss(StackPane root, StackPane overlay, Runnable onClose) {
        // Guard: already removed (e.g. ESC and backdrop both fire)
        if (!root.getChildren().contains(overlay)) return;

        fadeOut(overlay, () -> {
            root.getChildren().remove(overlay);
            if (root.getScene() != null)
                root.getScene().setOnKeyPressed(null);
            if (onClose != null)
                onClose.run();
        });
    }

    private static void fadeIn(StackPane overlay) {
        overlay.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(180), overlay);
        ft.setToValue(1);
        ft.play();
    }

    private static void fadeOut(StackPane overlay, Runnable onFinished) {
        FadeTransition ft = new FadeTransition(Duration.millis(140), overlay);
        ft.setFromValue(1);
        ft.setToValue(0);
        ft.setOnFinished(e -> onFinished.run());
        ft.play();
    }
}

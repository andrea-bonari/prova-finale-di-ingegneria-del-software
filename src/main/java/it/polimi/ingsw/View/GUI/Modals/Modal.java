package it.polimi.ingsw.View.GUI.Modals;

import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public final class Modal {
    private Modal() {
    }

    public static void show(Node base, Node content) {
        show(base, content, null);
    }

    public static void show(Node base, Node content, Runnable onClose) {
        Stage stage = (Stage) base.getScene().getWindow();
        StackPane sceneRoot = (StackPane) stage.getScene().getRoot();

        StackPane parent = findTopmostOverlay(sceneRoot);

        StackPane overlay = buildOverlay(parent);
        Group wrapper = new Group(content);
        StackPane.setAlignment(wrapper, Pos.CENTER);
        overlay.getChildren().add(wrapper);

        overlay.setOnMouseClicked(e -> {
            if (e.getTarget() == overlay)
                dismiss(sceneRoot, parent, overlay, onClose);
        });

        overlay.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE)
                dismiss(sceneRoot, parent, overlay, onClose);
        });

        overlay.setFocusTraversable(true);

        parent.getChildren().add(overlay);
        overlay.toFront();
        fadeIn(overlay, () -> overlay.requestFocus());
    }

    /**
     * Returns the deepest StackPane overlay currently open, or the scene root if
     * none.
     */
    private static StackPane findTopmostOverlay(StackPane root) {
        StackPane current = root;
        while (true) {
            StackPane child = current.getChildren().stream()
                    .filter(n -> n instanceof StackPane && n.getStyleClass().contains("modal-overlay"))
                    .map(n -> (StackPane) n)
                    .reduce((first, second) -> second) // last one = topmost
                    .orElse(null);
            if (child == null)
                return current;
            current = child;
        }
    }

    private static StackPane buildOverlay(StackPane parent) {
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("modal-overlay"); // marker class for findTopmostOverlay
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.55);");
        overlay.prefWidthProperty().bind(parent.widthProperty());
        overlay.prefHeightProperty().bind(parent.heightProperty());
        return overlay;
    }

    private static void dismiss(StackPane sceneRoot, StackPane parent, StackPane overlay, Runnable onClose) {
        if (!parent.getChildren().contains(overlay))
            return;
        fadeOut(overlay, () -> {
            parent.getChildren().remove(overlay);
            // Restore focus to the new topmost overlay (or scene root)
            StackPane newTop = findTopmostOverlay(sceneRoot);
            newTop.requestFocus();
            if (onClose != null)
                onClose.run();
        });
    }

    private static void fadeIn(StackPane overlay, Runnable onFinished) {
        overlay.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(180), overlay);
        ft.setToValue(1);
        ft.setOnFinished(e -> onFinished.run());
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

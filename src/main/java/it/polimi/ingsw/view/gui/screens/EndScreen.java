package it.polimi.ingsw.view.gui.screens;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import it.polimi.ingsw.dtos.DatabaseDTO;
import it.polimi.ingsw.dtos.LeaderBoardDTO;
import it.polimi.ingsw.view.gui.boardcomponents.PointIndicatorComponent;
import it.polimi.ingsw.view.gui.modals.DatabaseListModal;
import it.polimi.ingsw.view.gui.modals.Modal;
import it.polimi.ingsw.view.gui.utils.GUICommons;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class EndScreen extends VBox implements Screen {
    private Button checkLeaderboardButton;
    private boolean hasFinished = false;

    public EndScreen(LeaderBoardDTO players) {
        buildLayout(players);
        setAlignment(Pos.CENTER);
    }

    private void buildLayout(LeaderBoardDTO players) {
        HBox container = new HBox(5);
        container.setAlignment(Pos.BOTTOM_CENTER);

        for (int i = 0; i < players.entries().size(); i++) {
            container.getChildren().add(new Pane());
        }

        int[][] orders = {
                {},
                {0},
                {1, 0},
                {1, 0, 2},
                {2, 1, 3, 0},
                {2, 1, 3, 0, 4}
        };

        int[] order = orders[players.entries().size()];

        List<LeaderBoardDTO.LeaderBoardEntryDTO> sorted = players.entries().stream()
                .sorted(Comparator.comparingInt(LeaderBoardDTO.LeaderBoardEntryDTO::position))
                .toList();

        IntStream.range(0, sorted.size()).forEach(i -> {
            LeaderBoardDTO.LeaderBoardEntryDTO entry = sorted.get(i);
            VBox podiumBlock = GUICommons.build(new VBox(), vb -> {
                vb.setAlignment(Pos.BOTTOM_CENTER);
                vb.getChildren().addAll(
                        createTotem(i),
                        createPodiumSlot(i, sorted.size()),
                        createPlayerName(entry.nickname()),
                        new PointIndicatorComponent(entry.food(), entry.prestigePoints(), 40, 18)
                );
            });

            container.getChildren().set(order[i], podiumBlock);
        });

        checkLeaderboardButton = GUICommons.build(GUICommons.createActionButton("Check Leaderboard"), btn -> {
            btn.setDisable(true);
        });

        Button returnButton = GUICommons.build(GUICommons.createActionButton("Return to Lobby"), btn -> {
            btn.setOnAction(e -> {
                hasFinished = true;
            });
        });

        getChildren().addAll(
                GUICommons.build(new ImageView(
                        GUICommons.resourceUrl("proprietary/ui/title.png")
                ), image -> {
                    image.setFitWidth(520);
                    image.setPreserveRatio(true);
                }),
                container,
                new HBox(12, checkLeaderboardButton, returnButton) {{
                    setAlignment(Pos.CENTER);
                    setPadding(new javafx.geometry.Insets(30, 0, 0, 0));
                }}
        );
    }

    private StackPane createPodiumSlot(int rank, int total) {
        int height = 160 + (total - 1 - rank) * 40;  // rank 0 = tallest, scales to actual player count

        ImageView texture = GUICommons.build(new ImageView(GUICommons.resourceUrl("proprietary/ui/podium_slot.png")), img -> {
            img.setFitHeight(height);
            img.setPreserveRatio(false);
            img.setFitWidth(150);
        });

        Label placeLabel = GUICommons.build(new Label(String.valueOf(rank + 1)), lbl -> {
            lbl.setAlignment(Pos.CENTER);
            lbl.setStyle("""
                        -fx-text-fill: #f6d33b;
                        -fx-font-size: 70px;
                        -fx-font-weight: bold;
                        -fx-effect: dropshadow(gaussian, black, 8, 0.7, 0, 2);
                    """);
        });

        return new StackPane(texture, placeLabel);
    }

    private ImageView createTotem(int rank) {
        ImageView totem = GUICommons.build(new ImageView(new Image(GUICommons.resourceUrl("proprietary/totems/totem_place_%d.png", rank))), t -> {
            t.setFitWidth(150);
            t.setFitHeight(150);
            t.setPreserveRatio(true);
        });

        TranslateTransition jump = GUICommons.build(new TranslateTransition(Duration.millis(650), totem), jt -> {
            jt.setFromY(0);
            jt.setToY(-18);
            jt.setAutoReverse(true);
            jt.setCycleCount(Animation.INDEFINITE);
            jt.setInterpolator(Interpolator.EASE_BOTH);
        });

        ScaleTransition squash = GUICommons.build(new ScaleTransition(Duration.millis(650), totem), st -> {
            st.setFromX(1.0);
            st.setFromY(1.0);
            st.setToX(1.06);
            st.setToY(0.94);
            st.setAutoReverse(true);
            st.setCycleCount(Animation.INDEFINITE);
            st.setInterpolator(Interpolator.EASE_BOTH);
        });

        new ParallelTransition(jump, squash).play();

        return totem;
    }

    private Label createPlayerName(String name) {
        return GUICommons.build(new Label(name), lbl -> {
            lbl.setAlignment(Pos.CENTER);
            lbl.setStyle("""
                        -fx-text-fill: white;
                        -fx-font-size: 24px;
                        -fx-font-weight: bold;
                        -fx-effect: dropshadow(gaussian, black, 5, 0.6, 0, 1);
                    """);
        });
    }

    public void enableLeaderboardButton(DatabaseDTO dbDTO) {
        checkLeaderboardButton.setDisable(false);
        checkLeaderboardButton.setOnAction(_ -> {
            Modal.show(this, new DatabaseListModal(dbDTO));
        });
    }

    public boolean hasFinished() {
        return hasFinished;
    }
}
package it.polimi.ingsw.view.gui.modals;

import it.polimi.ingsw.dtos.DatabaseDTO;
import it.polimi.ingsw.view.gui.utils.GUICommons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

public class DatabaseListModal extends StackPane {

    private static final double RANK_COL_WIDTH = 40;
    private static final double PRESTIGE_COL_WIDTH = 130;
    private static final double MODAL_WIDTH = 600;

    public DatabaseListModal(DatabaseDTO database) {
        buildLayout(database);
    }

    private void buildLayout(DatabaseDTO database) {
        setStyle("-fx-background-color: rgba(0,0,0,0.46); -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255,255,255,0.08); -fx-border-width: 1;");
        setPadding(new Insets(18));
        setAlignment(Pos.CENTER);

        VBox rows = new VBox();
        rows.getChildren().add(createHeader());

        double maxPrestige = database.entries().stream()
                .mapToInt(DatabaseDTO.DatabaseEntryDTO::prestige)
                .max()
                .orElse(0);

        database.entries().forEach(entry -> rows.getChildren().add(createRow(entry, (int) maxPrestige)));

        getChildren().add(GUICommons.build(new ScrollPane(rows), sp -> {
            sp.setFitToWidth(true);
            sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            sp.setMaxHeight(420);

            sp.setMinWidth(MODAL_WIDTH);
            sp.setMaxWidth(MODAL_WIDTH);

            sp.getStyleClass().add("leaderboard-scroll");
        }));
    }

    private HBox createHeader() {
        return GUICommons.build(new HBox(12), h -> {
            h.setPadding(new Insets(8, 16, 8, 16));
            h.setAlignment(Pos.CENTER_LEFT);

            h.getChildren().addAll(
                    GUICommons.build(styledHeaderLabel("#"), lbl -> {
                        lbl.setMinWidth(RANK_COL_WIDTH);
                        lbl.setMaxWidth(RANK_COL_WIDTH);
                        lbl.setAlignment(Pos.CENTER);
                    }),
                    GUICommons.build(styledHeaderLabel("Nickname"), lbl -> {
                        HBox.setHgrow(lbl, Priority.ALWAYS);
                        lbl.setMaxWidth(Double.MAX_VALUE);
                        lbl.setAlignment(Pos.CENTER_LEFT);
                    }),
                    GUICommons.build(styledHeaderLabel("Prestige"), lbl -> {
                        lbl.setMinWidth(PRESTIGE_COL_WIDTH);
                        lbl.setMaxWidth(PRESTIGE_COL_WIDTH);
                        lbl.setAlignment(Pos.CENTER_RIGHT);
                    })
            );
        });
    }

    private HBox createRow(DatabaseDTO.DatabaseEntryDTO entry, int maxPrestige) {
        return GUICommons.build(new HBox(12), row -> {
            row.setPadding(new Insets(10, 16, 10, 16));
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-border-color: rgba(255,255,255,0.10); -fx-border-width: 0 0 1 0;");

            row.setOnMouseEntered(e -> row.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.06); -fx-border-color: rgba(255,255,255,0.10); -fx-border-width: 0 0 1 0;"));
            row.setOnMouseExited(e -> row.setStyle(
                    "-fx-border-color: rgba(255,255,255,0.10); -fx-border-width: 0 0 1 0;"));

            StackPane badge = createPositionBadge(entry.position());

            Label nickLabel = GUICommons.build(new Label(entry.nickname()), lbl -> {
                lbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");
                HBox.setHgrow(lbl, Priority.ALWAYS);
                lbl.setMaxWidth(Double.MAX_VALUE);
            });

            HBox prestigeBox = GUICommons.build(createPrestigeBar(entry.prestige(), maxPrestige), box -> {
                box.setMinWidth(PRESTIGE_COL_WIDTH);
                box.setMaxWidth(PRESTIGE_COL_WIDTH);
                box.setAlignment(Pos.CENTER_RIGHT);
            });

            row.getChildren().addAll(badge, nickLabel, prestigeBox);
        });
    }

    private StackPane createPositionBadge(int position) {
        return GUICommons.build(new StackPane(), badge -> {
            badge.setMinWidth(RANK_COL_WIDTH);
            badge.setMaxWidth(RANK_COL_WIDTH);
            badge.setAlignment(Pos.CENTER);

            Circle circle = GUICommons.build(new Circle(14), c -> {
                c.setFill(switch (position) {
                    case 1 -> Color.web("#FAC775");
                    case 2 -> Color.web("#D3D1C7");
                    case 3 -> Color.web("#F5C4B3");
                    default -> Color.web("#EFEFEF");
                });
            });

            Label label = GUICommons.build(new Label(String.valueOf(position)), lbl -> {
                lbl.setStyle("""
                            -fx-font-size: 13px;
                            -fx-font-weight: bold;
                        """);

                lbl.setTextFill(switch (position) {
                    case 1 -> Color.web("#633806");
                    case 2 -> Color.web("#2C2C2A");
                    case 3 -> Color.web("#4A1B0C");
                    default -> Color.web("#888780");
                });
            });

            badge.getChildren().addAll(circle, label);
        });
    }

    private HBox createPrestigeBar(int prestige, int maxPrestige) {
        return GUICommons.build(new HBox(8), box -> {
            box.setAlignment(Pos.CENTER_RIGHT);

            Label valueLabel = GUICommons.build(new Label(String.format("%,d", prestige)), lbl -> {
                lbl.setStyle("""
                            -fx-font-size: 13px;
                            -fx-text-fill: white;
                            -fx-min-width: 50px;
                            -fx-alignment: center-right;
                        """);
            });

            double pct = (maxPrestige == 0) ? 0 : (double) prestige / maxPrestige;

            Rectangle track = GUICommons.build(new Rectangle(72, 5), r -> {
                r.setArcWidth(5);
                r.setArcHeight(5);
                r.setFill(Color.web("#3a3a3a"));
            });

            Rectangle fill = GUICommons.build(new Rectangle(72 * pct, 5), r -> {
                r.setArcWidth(5);
                r.setArcHeight(5);
                r.setFill(Color.web("#7F77DD"));
            });

            StackPane bar = GUICommons.build(new StackPane(track, fill), sp -> {
                sp.setAlignment(Pos.CENTER_LEFT);
            });

            box.getChildren().addAll(valueLabel, bar);
        });
    }

    private Label styledHeaderLabel(String text) {
        Label label = new Label(text.toUpperCase());
        label.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: white;");
        return label;
    }
}
package it.polimi.ingsw.View.GUI.Screens;

import it.polimi.ingsw.DTOs.LeaderBoardDTO;
import it.polimi.ingsw.View.GUI.BoardComponents.PointIndicatorComponent;
import it.polimi.ingsw.View.GUI.Utils.GUICommons;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class EndScreen extends VBox {
    public EndScreen(LeaderBoardDTO players) {
        buildLayout(players);
        setAlignment(Pos.CENTER);
    }

    private void buildLayout(LeaderBoardDTO players) {
        HBox container = new HBox(5);
        container.setAlignment(Pos.BOTTOM_CENTER);

        for (int i = 0; i < 5; i++) {
            container.getChildren().add(new Pane());
        }

        players.entries().forEach(entry -> {
            VBox podiumBlock = GUICommons.build(new VBox(), vb -> {
                vb.setAlignment(Pos.BOTTOM_CENTER);

                vb.getChildren().addAll(
                        createTotem(entry),
                        createPodiumSlot(entry.position()),
                        createPlayerName(entry.nickname()),
                        new PointIndicatorComponent(entry.food(), entry.prestigePoints(), 40, 18)
                );
            });

            int[] order = {2, 1, 3, 0, 4};
            int containerPos = order[entry.position()];

            container.getChildren().set(containerPos, podiumBlock);
        });

        getChildren().add(GUICommons.build(new ImageView(
                GUICommons.resourceUrl("proprietary/ui/title.png")
        ), image -> {
            image.setFitWidth(520);
            image.setPreserveRatio(true);
        }));

        getChildren().add(container);
    }

    private StackPane createPodiumSlot(int place) {
        int height = 160 + (4 - place) * 40;

        ImageView texture = GUICommons.build(new ImageView(GUICommons.resourceUrl("proprietary/ui/podium_slot.png")), img -> {
            img.setFitHeight(height);
            img.setPreserveRatio(false);
            img.setFitWidth(150);
        });

        Label placeLabel = GUICommons.build(new Label(String.valueOf(place + 1)), lbl -> {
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

    private ImageView createTotem(LeaderBoardDTO.LeaderBoardEntryDTO result){
        ImageView totem = GUICommons.build(new ImageView(new Image(GUICommons.resourceUrl("proprietary/totems/totem_place_%d.png", result.position()))), t -> {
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

    private Label createPlayerName(String name){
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

    // private void createServerLeaderBoard(DatabaseDTO DBDatas){
    //     VBox board=new VBox(6);
    //     board.setPrefSize(330,330);
    //     board.relocate(1540,40);
    //     board.setStyle( "-fx-background-color: #5b1f35;" +
    //             "-fx-border-color: white;" +
    //             "-fx-border-width: 2;" +
    //             "-fx-padding: 10;" +
    //             "-fx-background-radius: 8;" +
    //             "-fx-border-radius: 8;");
    //     Label title=new Label("Server Ranking");
    //     title.setPrefWidth(300);
    //     title.setAlignment(Pos.CENTER);
    //     title.setStyle("-fx-text-fill: #f6d33b;" +
    //             "-fx-font-size: 20px;" +
    //             "-fx-font-weight: bold;");

    //     String[][]allPlayers={{"1", "Zortak", "92"},
    //             {"2", "Mokhado", "87"},
    //             {"3", "Fumarson", "81"},
    //             {"4", "Gruk", "76"},
    //             {"5", "Thalara", "71"},
    //             {"6", "Koro", "68"},
    //             {"7", "Nara", "65"},
    //             {"8", "Tuma", "61"},
    //             {"9", "Boro", "58"},
    //             {"10", "Laka", "54"}};
    //     VBox rankingRows=new VBox(6);
    //     ScrollPane scroll=new ScrollPane(rankingRows);
    //     scroll.setPrefSize(310,185);
    //     scroll.setFitToWidth(true);
    //     scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    //     scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    //     scroll.setStyle( "-fx-background: transparent;" +
    //             "-fx-background-color: transparent;" +
    //             "-fx-control-inner-background: transparent;");
    //     Runnable loadTopFive=()->{
    //         rankingRows.getChildren().clear();
    //         int limit=Math.min(5,allPlayers.length);
    //         for (int i=0;i<limit;i++){
    //             String[] player=allPlayers[i];
    //             boolean isYou=player[1].equalsIgnoreCase(yourNickname);
    //             rankingRows.getChildren().add(createRankingRow(player[0],isYou?player[1]+" (YOU) :":player[1],Integer.parseInt(player[2]),isYou));
    //         }
    //     };
    //     Runnable loadAll=()->{
    //         rankingRows.getChildren().clear();
    //         for(String[] player: allPlayers){
    //             boolean isYou=player[1].equalsIgnoreCase(yourNickname);
    //             rankingRows.getChildren().add(createRankingRow(player[0],isYou?player[1]+" (YOU)":player[1],Integer.parseInt(player[2]),isYou));
    //         }
    //     };
    //     loadTopFive.run();
    //     Button toggleButton=new Button("Mostra di più ▼");
    //     toggleButton.setPrefSize(130, 28);
    //     toggleButton.setStyle("-fx-background-color: rgba(255,255,255,0.12);" +
    //             "-fx-background-radius: 8;" +
    //             "-fx-border-color: rgba(255,255,255,0.25);" +
    //             "-fx-border-radius: 8;" +
    //             "-fx-text-fill: white;" +
    //             "-fx-font-size: 12px;" +
    //             "-fx-font-weight: bold;" +
    //             "-fx-cursor: hand;");
    //     ScaleTransition hoverIn=new ScaleTransition(Duration.millis(120),toggleButton);
    //     hoverIn.setToX(1.05);
    //     hoverIn.setToY(1.05);
    //     ScaleTransition hoverOut=new ScaleTransition(Duration.millis(120),toggleButton);
    //     hoverOut.setToX(1);
    //     hoverOut.setToY(1);
    //     toggleButton.setOnMouseClicked(e->hoverIn.playFromStart());
    //     toggleButton.setOnMouseClicked(e->hoverOut.playFromStart());
    //     boolean[]expanded={false};
    //     toggleButton.setOnAction(e->{
    //         expanded[0]=!expanded[0];
    //         if(expanded[0]){
    //             loadAll.run();
    //             board.setPrefHeight(520);
    //             scroll.setPrefHeight(370);
    //             scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
    //             toggleButton.setText("Mostra meno ▲");
    //         }else{
    //             loadTopFive.run();
    //             board.setPrefHeight(330);
    //             scroll.setPrefHeight(185);
    //             scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    //             toggleButton.setText("Mostra di più ▼");
    //         }
    //     });
    //     Region spacer=new Region();
    //     spacer.setPrefHeight(14);
    //     HBox yourRow=createRankingRow(String.valueOf(yourServerPosition),yourNickname+" (YOU)",yourScore,true);
    //     board.getChildren().addAll(title,scroll,toggleButton,spacer,yourRow);
    //     getChildren().add(board);
    // }
    // private HBox createRankingRow(String position,String nickname,int score,boolean highlight){
    //     HBox row=new HBox(10);
    //     row.setAlignment(Pos.CENTER_LEFT);
    //     row.setPrefSize(300,34);
    //     row.setStyle("-fx-background-color: " + (highlight ? "#f6d33b" : "rgba(255,255,255,0.08)") + ";" +
    //             "-fx-background-radius: 6;" +
    //             "-fx-padding: 4 8 4 8;");
    //     String textColor=highlight?"black" : "white";
    //     Label pos=new Label(position);
    //     pos.setPrefWidth(38);
    //     pos.setAlignment(Pos.CENTER);
    //     pos.setStyle("-fx-text-fill: " + textColor + ";" +
    //             "-fx-font-size: 16px;" +
    //             "-fx-font-weight: bold;");
    //     Label name=new Label(nickname);
    //     name.setPrefWidth(170);
    //     name.setStyle("-fx-text-fill: " + textColor + ";" +
    //             "-fx-font-size: 16px;" +
    //             "-fx-font-weight: bold;");
    //     Label points=new Label(String.valueOf(score));
    //     points.setPrefWidth(60);
    //     points.setAlignment(Pos.CENTER_RIGHT);
    //     points.setStyle( "-fx-text-fill: " + textColor + ";" +
    //             "-fx-font-size: 16px;" +
    //             "-fx-font-weight: bold;");
    //     row.getChildren().addAll(pos,name,points);
    //     return row;
    // }
}
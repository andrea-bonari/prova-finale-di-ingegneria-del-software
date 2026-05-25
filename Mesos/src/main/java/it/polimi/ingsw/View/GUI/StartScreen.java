package it.polimi.ingsw.View.GUI;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class StartScreen extends Pane {

    private final Stage stage;
    private final ImageView background;

    private MediaPlayer musicPlayer;
    private MediaPlayer videoPlayer;

    private Button playButton;
    private Button replayButton;
    private Button rulesButton;
    private Button tutorialButton;
    private Button exitButton;

    public StartScreen(Stage stage){
        this.stage=stage;
        setPrefSize(1500,820);

        background=new ImageView();
        background.setFitWidth(1500);
        background.setFitHeight(820);
        background.setPreserveRatio(false);
        background.setImage(new Image(GuiAssets.url("animated_background.gif")));

        getChildren().add(background);

        startMusic();
        buildLayout();
    }

    private void buildLayout(){


        ImageView logo=new ImageView(new Image(GuiAssets.url("Title.png")));
        logo.setFitHeight(110);
        logo.setPreserveRatio(true);
        logo.relocate(120,100);

        playButton=new GameButton(GuiAssets.url("ButtonGioca.png"));
        replayButton=new GameButton(GuiAssets.url("ButtonGioca.png"));
        rulesButton=new GameButton(GuiAssets.url("ButtonGioca.png"));
        tutorialButton=new GameButton(GuiAssets.url("ButtonGioca.png"));
        exitButton=new GameButton(GuiAssets.url("ButtonGioca.png"));

        playButton.setOnAction(e->startGame());
        replayButton.setOnAction(e->System.out.println("replay"));
        rulesButton.setOnAction(e->System.out.println("Ruling"));
        tutorialButton.setOnAction(e->System.out.println("Tutorial"));
        exitButton.setOnAction(e->stage.close());

        VBox buttonColunm=new VBox(10);
        buttonColunm.setAlignment(Pos.CENTER_LEFT);
        buttonColunm.getChildren().addAll(playButton,
                replayButton,
                rulesButton,
                tutorialButton
                ,exitButton
        );
        buttonColunm.relocate(170,280);

        Pane videoBox=new Pane();
        videoBox.setPrefSize(760,430);
        videoBox.relocate(620,210);
        videoBox.setStyle( "-fx-background-color: rgba(0,0,0,0.55);" +
                "-fx-border-color: white;" +
                "-fx-border-width: 3;" +
                "-fx-background-radius: 18;" +
                "-fx-border-radius: 18;"
        );

        MediaView videoView=createLoopVideo(GuiAssets.url("video.mp4"),
                760,
                430
        );

        videoView.relocate(0,0);

        Rectangle clip=new Rectangle(760,430);
        clip.setArcHeight(18);
        clip.setArcWidth(18);
        videoView.setClip(clip);

        videoBox.getChildren().add(videoView);

        getChildren().addAll(
                logo,
                buttonColunm,
                videoBox
        );
        videoBox.toFront();
    }

    private void startMusic(){
        try{
            Media media=new Media(GuiAssets.url("Sound.mp3"));
            musicPlayer=new MediaPlayer(media);

            musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            musicPlayer.setVolume(0.35);
            musicPlayer.play();
        }
        catch(RuntimeException e){
            System.out.println("Audio unavailable: "+e.getMessage());
            musicPlayer=null;
        }
    }

    private MediaView createLoopVideo(String path,double width,double height){
        try{
            Media media=new Media(path);
            videoPlayer=new MediaPlayer(media);

            MediaView mediaView=new MediaView(videoPlayer);
            mediaView.setFitWidth(width);
            mediaView.setFitHeight(height);
            mediaView.setPreserveRatio(false);

            videoPlayer.setMute(true);
            videoPlayer.setCycleCount(MediaPlayer.INDEFINITE);

            videoPlayer.setOnReady(()->{
                System.out.println("Video Ready");
                videoPlayer.play();
            });

            videoPlayer.setOnError(()->{
                System.out.println("Video Error"+videoPlayer.getError());
            });

            media.setOnError(()->{
                System.out.println("Media Error"+media.getError());
            });
            return mediaView;
        }
        catch(RuntimeException e){
            System.out.println("Video unavailable: "+e.getMessage());
            videoPlayer=null;
            return new MediaView();
        }
    }

    private void startGame(){
        if(musicPlayer!=null){
            musicPlayer.stop();
        }
        if(videoPlayer!=null){
            videoPlayer.stop();
        }

        Board board=new Board();
        Scene boardScene=new Scene(board,1500,820);
        stage.setScene(boardScene);
    }
}

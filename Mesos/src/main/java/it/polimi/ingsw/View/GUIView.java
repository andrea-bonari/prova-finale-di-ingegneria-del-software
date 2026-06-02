package it.polimi.ingsw.View;

import it.polimi.ingsw.Client.ClientController;
import it.polimi.ingsw.DTOs.DatabaseDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LeaderBoardDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.DTOs.PlayerDTO;
import it.polimi.ingsw.DTOs.TurnOrderCardDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.View.GUI.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.List;

public class GUIView extends Application implements ViewInterface {
    private Pane currentScreen;
    private StackPane content;
    private Stage primaryStage;
	private Player me;
    private HashMap<String, Card> cards;
    private List<OfferCard> path;

    public GUIView() {
        instance = this;
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Mesos");

        content = new StackPane();
        StackPane root = new StackPane();
        ImageView background = GUICommons.createBackground("proprietary/animated_background.gif", 1280, 720);
        
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());

        root.getChildren().addAll(background, content);

        primaryStage.setScene(GUICommons.createScene(root, 1280, 720));

		primaryStage.setFullScreen(true);
		primaryStage.setFullScreenExitHint("");

		root.setOnKeyPressed(e -> {
			if(e.getCode()==KeyCode.ESCAPE && primaryStage.isFullScreen())
				primaryStage.setFullScreen(false);
			else if(e.getCode()==KeyCode.F11 && !primaryStage.isFullScreen())
				primaryStage.setFullScreen(true);
		});

        primaryStage.setOnCloseRequest(e -> {
            Platform.exit();
            System.exit(0);
        });

        primaryStage.getIcons().add(new Image(GUICommons.url("proprietary/Icon.png")));
    }

    private static GUIView instance;

    public static GUIView getInstance() {
        if (instance == null) {
            new Thread(() -> launch()).start();
            while(instance == null) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        return instance;
    }

    @Override
    public void update(GameDTO gameDTO) {
        runOnFxThread(() -> {
            if (!(currentScreen instanceof Board)) {
                showScreen(new Board(gameDTO));
            }

            ((Board) currentScreen).update(gameDTO);
        });
    }

    @Override
    public void showMessage(String message) {
        runOnFxThread(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Message");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    @Override
    public void showError(String error) {
        runOnFxThread(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(error);
            alert.showAndWait();
        });
    }

    @Override
    public void setDependencies(HashMap<String, Card> cards, List<OfferCard> path) {
        this.cards = cards;
        this.path = path;
    }

    @Override
    public void askPickCards(Session session, int[] cardsAmount) {
        // TODO Auto-generated method stub
    }

    @Override
    public void askPlaceTotem(Session session) {
        // TODO Auto-generated method stub
    }

    @Override
    public void askLobbySelection(Session session, LobbyStatusDTO dto) {
        runOnFxThread(() -> {
            showScreen(new LobbySelectScreen(dto, session));
        });
    }

	@Override
	public void askReturnToLobby(Session session)
	{

	}

	@Override
    public void updateLobbyStatus(LobbyStatusDTO.LobbyEntryDTO dto) {
        runOnFxThread(() -> {
            showScreen(new LobbyStatusScreen(dto, me));
        });
    }

    @Override
    public void askPlayerUsername(Session session, ClientController controller, boolean retry) {
        runOnFxThread(() -> {
            if (retry) {
                ((LoginScreen) currentScreen).retry(session, controller);
            } else {
                showScreen(new LoginScreen(session, controller));
            }
        });
    }

    private void runOnFxThread(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }

    @Override
    public void showLeaderBoard(LeaderBoardDTO winners) {
        // TODO Auto-generated method stub
    }

    @Override
    public void setPlayer(Player me) {
        this.me = me;
    }

    @Override
    public void showGlobalLeaderBoard(DatabaseDTO winners) {
        // TODO Auto-generated method stub
    }

    @Override
    public void intro() {
        runOnFxThread(() -> {
            // Fully-populated sample GameDTO for GUI testing
            // showScreen(new Board(new GameDTO(
            //     "PLAYING",
            //     3,
            //     2,
            //     new TurnOrderCardDTO(List.of("p1", "p2"), List.of(2, 1)),
            //     List.of(
            //         new OfferCardDTO('a', null, 1, 0, 0),
            //         new OfferCardDTO('b', null, 1, 0, 0),
            //         new OfferCardDTO('c', null, 1, 0, 0),
            //         new OfferCardDTO('d', null, 1, 0, 0),
            //         new OfferCardDTO('e', null, 1, 0, 0),
            //         new OfferCardDTO('f', null, 1, 0, 0),
            //         new OfferCardDTO('g', null, 1, 0, 0)
            //     ),
            //     List.of("UR1", "UR2", "UR3"),
            //     List.of("LR1", "LR2"),
            //     List.of("p1", "p2"),
            //     List.of(
            //         new PlayerDTO("p1", "Andrea", 5, 12, List.of("c1", "c2")),
            //         new PlayerDTO("p2", "Tommaso", 3, 8, List.of("c3"))
            //     )
            // )));
            showScreen(new IntroScreen());
            primaryStage.show();
        });

        // while(true)  {
        //     try {
        //         Thread.sleep(100);
        //     } catch (InterruptedException e) {
        //         e.printStackTrace();
        //     }
        // }
        
        while (currentScreen == null || !((IntroScreen) currentScreen).hasFinished()) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

		runOnFxThread(() -> {
			try
			{
				Image cursorImage=new Image(GUICommons.url("proprietary/cursor.png"), 32, 32, true, true);
				ImageCursor customCursor=new ImageCursor(cursorImage, 0, 0);
				primaryStage.getScene().setCursor(customCursor);
			} catch(Exception e)
			{
				primaryStage.getScene().setCursor(Cursor.DEFAULT);
			}
		});
    }

    public void showScreen(Pane screen) {
        content.getChildren().setAll(screen);
        currentScreen = screen;
    }
}

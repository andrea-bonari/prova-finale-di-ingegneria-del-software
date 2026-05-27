package it.polimi.ingsw.View.GUI;

import java.util.HashMap;
import java.util.List;

import it.polimi.ingsw.Client.ClientController;
import it.polimi.ingsw.Client.ClientPlayer;
import it.polimi.ingsw.DTOs.DatabaseDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LeaderBoardDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.View.ViewInterface;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class GUIView extends Application implements ViewInterface {
    private Pane currentScreen;
    private Stage primaryStage;
	private ClientPlayer me;
    private HashMap<String, Card> cards;
    private List<OfferCard> path;

    public GUIView() {
        instance = this;
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Mesos");

        primaryStage.setOnCloseRequest(e -> {
            Platform.exit();
            System.exit(0);
        });

        // set java application icon
        primaryStage.getIcons().add(new javafx.scene.image.Image(GuiAssets.url("proprietary/Icon.png")));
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
    public void askLobbySelection(Session session, List<String> availableLobbies) {
        runOnFxThread(() -> {
            currentScreen = new LobbySelectScreen(availableLobbies, session);
            primaryStage.setScene(GUICommons.createScene(currentScreen));
        });
    }

    @Override
    public void updateLobbyStatus(LobbyStatusDTO dto) {
        runOnFxThread(() -> {
            currentScreen = new LobbyStatusScreen(dto, me);
            primaryStage.setScene(GUICommons.createScene(currentScreen));
        });
    }

    @Override
    public void askPlayerUsername(Session session, ClientController controller, boolean retry) {
        runOnFxThread(() -> {
            if (retry) {
                ((LoginScreen) currentScreen).retry(session, controller);
            } else {
                currentScreen = new LoginScreen(session, controller);
                primaryStage.setScene(GUICommons.createScene(currentScreen));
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
    public void setPlayer(ClientPlayer me) {
        this.me = me;
    }

    @Override
    public void showGlobalLeaderBoard(DatabaseDTO winners) {
        // TODO Auto-generated method stub
    }

    @Override
    public void intro() {
        runOnFxThread(() -> {
            currentScreen = new IntroScreen();
            primaryStage.setScene(GUICommons.createScene(currentScreen));
            primaryStage.show();
        });
        
        while (currentScreen == null || !((IntroScreen) currentScreen).hasFinished()) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}

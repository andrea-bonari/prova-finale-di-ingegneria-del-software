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
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GUIView extends Application implements ViewInterface {
    private StartScreen startScreen;

    public GUIView() {
        instance = this;
    }

    @Override
    public void start(Stage primaryStage) {
        startScreen = new StartScreen(primaryStage);
        primaryStage.setScene(new Scene(startScreen));
        primaryStage.setTitle("Mesos");
        primaryStage.show();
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
        // TODO Auto-generated method stub
    }

    @Override
    public void showMessage(String message) {
        // TODO Auto-generated method stub
    }

    @Override
    public void showError(String error) {
        // TODO Auto-generated method stub
    }

    @Override
    public void setDependencies(HashMap<String, Card> cards, List<OfferCard> path) {
        // TODO Auto-generated method stub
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
        // TODO Auto-generated method stub
    }

    @Override
    public void updateLobbyStatus(LobbyStatusDTO dto) {
        // TODO Auto-generated method stub
    }

    @Override
    public void askPlayerUsername(Session session, ClientController controller, boolean retry) {
        // TODO Auto-generated method stub
    }

    @Override
    public void showLeaderBoard(LeaderBoardDTO winners) {
        // TODO Auto-generated method stub
    }

    @Override
    public void setPlayer(ClientPlayer me) {
        // TODO Auto-generated method stub
    }

    @Override
    public void showGlobalLeaderBoard(DatabaseDTO winners) {
        // TODO Auto-generated method stub
    }

    @Override
    public void intro() {
        // TODO Auto-generated method stub
    }
}

package it.polimi.ingsw.View;

import it.polimi.ingsw.Client.ClientController;
import it.polimi.ingsw.DTOs.DatabaseDTO;
import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LeaderBoardDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.View.GUI.Modals.MessageModal;
import it.polimi.ingsw.View.GUI.Modals.Modal;
import it.polimi.ingsw.View.GUI.Screens.BoardScreen;
import it.polimi.ingsw.View.GUI.Screens.EndScreen;
import it.polimi.ingsw.View.GUI.Screens.IntroScreen;
import it.polimi.ingsw.View.GUI.Screens.LobbySelectScreen;
import it.polimi.ingsw.View.GUI.Screens.LobbyStatusScreen;
import it.polimi.ingsw.View.GUI.Screens.LoginScreen;
import it.polimi.ingsw.View.GUI.Utils.GUICommons;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.List;

public class GUIView extends Application implements ViewInterface {
    private volatile Pane currentScreen;
    private StackPane content;
    private Stage primaryStage;
    private Player me;

    private HashMap<String, Card> cards;
    private List<OfferCard> path;
    private ClientController controller;

    private static final Object instanceLock = new Object();
    private final Object screenStateLock = new Object();

    public GUIView() {
        synchronized (instanceLock) {
            instance = this;
            instanceLock.notifyAll();
        }
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Mesos");

        content = new StackPane();
        StackPane root = new StackPane();
        ImageView background = GUICommons.createBackground("proprietary/ui/animated_background.gif", 1280, 720);

        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());

        root.getChildren().addAll(background, content);

        primaryStage.setScene(GUICommons.createScene(root, 1280, 720));
        primaryStage.setFullScreen(true);
        primaryStage.setFullScreenExitHint("");
        primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        root.setOnKeyPressed(e -> {
            if(e.getCode() == KeyCode.F11)
                primaryStage.setFullScreen(!primaryStage.isFullScreen());
        });

        primaryStage.setOnCloseRequest(e -> {
            Platform.exit();
            System.exit(0);
        });

        primaryStage.getIcons().add(new Image(GUICommons.resourceUrl("proprietary/ui/icon.png")));
    }

    private static volatile GUIView instance;

    public static GUIView getInstance() {
        if (instance == null) {
            synchronized (instanceLock) {
                if (instance == null) {
                    new Thread(() -> launch(GUIView.class)).start();
                    while (instance == null) {
                        try {
                            instanceLock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
        return instance;
    }

    @Override
    public void update(GameDTO gameDTO) {
        runOnFxThread(() -> {
            if (!(currentScreen instanceof BoardScreen)) {
                showScreen(new BoardScreen(gameDTO, cards, path, me));
            }
            ((BoardScreen) currentScreen).update(gameDTO);
        });
    }

    @Override
    public void showMessage(String message) {
        runOnFxThread(() -> Modal.show(content, new MessageModal("Message", message)));
    }

    @Override
    public void showError(String error) {
        runOnFxThread(() -> Modal.show(content, new MessageModal("Error", error)));
    }

    @Override
    public void setDependencies(HashMap<String, Card> cards, List<OfferCard> path, ClientController controller) {
        this.cards = cards;
        this.path = path;
        this.controller = controller;
    }

    @Override
    public void askPickCards(Session session, int[] cardsAmount) {
        if (!(currentScreen instanceof BoardScreen)) {
            showError("Cannot pick cards right now");
            return;
        }
        runOnFxThread(() -> ((BoardScreen) currentScreen).askPickCards(session, cardsAmount));
    }

    @Override
    public void askPlaceTotem(Session session) {
        synchronized (screenStateLock) {
            while (!(currentScreen instanceof BoardScreen)) {
                try {
                    screenStateLock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    e.printStackTrace();
                    return;
                }
            }
        }

        runOnFxThread(() -> ((BoardScreen) currentScreen).askPlaceTotem(session));
    }

    @Override
    public void askLobbySelection(Session session, LobbyStatusDTO dto) {
        runOnFxThread(() -> showScreen(new LobbySelectScreen(dto, session)));
    }

    @Override
    public void askReturnToLobby(Session session) {
        // Spin up a thread to monitor the EndScreen completion state safely
        new Thread(() -> {
            while (currentScreen == null || !currentScreen.getClass().equals(EndScreen.class) || !((EndScreen) currentScreen).hasFinished()) {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException ignored) {}
            }
            // Once the EndScreen signals it's finished, kick the lock to wake up the block below
            synchronized (screenStateLock) {
                screenStateLock.notifyAll();
            }
        }).start();

        synchronized (screenStateLock) {
            while (currentScreen == null || !currentScreen.getClass().equals(EndScreen.class) || !((EndScreen) currentScreen).hasFinished()) {
                try {
                    screenStateLock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    e.printStackTrace();
                    return;
                }
            }
        }

        try {
            session.requestLobbyList();
        } catch (Exception e) {
            showError("Failed to return to lobby selection: " + e.getMessage());
        }
    }

    @Override
    public void updateLobbyStatus(LobbyStatusDTO.LobbyEntryDTO dto) {
        runOnFxThread(() -> showScreen(new LobbyStatusScreen(dto, me)));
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
        runOnFxThread(() -> showScreen(new EndScreen(winners)));
    }

    @Override
    public void setPlayer(Player me) {
        this.me = me;
        if (currentScreen instanceof BoardScreen) {
            runOnFxThread(() -> ((BoardScreen) currentScreen).setPlayer(me));
        }
    }

    @Override
    public void showGlobalLeaderBoard(DatabaseDTO winners) {
        runOnFxThread(() -> ((EndScreen) currentScreen).enableLeaderboardButton(winners));
    }

    @Override
    public void intro() {
        runOnFxThread(() -> {
            IntroScreen introScreen = new IntroScreen();
            showScreen(introScreen);
            primaryStage.show();

            new Thread(() -> {
                while (!introScreen.hasFinished()) {
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException ignored) {}
                }
                synchronized (screenStateLock) {
                    screenStateLock.notifyAll();
                }
            }).start();
        });

        synchronized (screenStateLock) {
            while (currentScreen == null || !(currentScreen instanceof IntroScreen) || !((IntroScreen) currentScreen).hasFinished()) {
                try {
                    screenStateLock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    e.printStackTrace();
                    return;
                }
            }
        }

        runOnFxThread(() -> {
            try {
                Image cursorImage = new Image(GUICommons.resourceUrl("proprietary/cursors/cursor.png"), 32, 32, true, true);
                ImageCursor customCursor = new ImageCursor(cursorImage, 0, 0);
                primaryStage.getScene().setCursor(customCursor);
            } catch(Exception e) {
                primaryStage.getScene().setCursor(Cursor.DEFAULT);
            }
        });
    }

    public void showScreen(Pane screen) {
        if (!Platform.isFxApplicationThread()) {
            throw new IllegalStateException("showScreen must be called from the JavaFX Application Thread");
        }
        
        synchronized (screenStateLock) {
            content.getChildren().setAll(screen);
            currentScreen = screen;
            screenStateLock.notifyAll();
        }
    }
}
package it.polimi.ingsw.view;

import it.polimi.ingsw.client.ClientController;
import it.polimi.ingsw.dtos.DatabaseDTO;
import it.polimi.ingsw.dtos.GameDTO;
import it.polimi.ingsw.dtos.LeaderBoardDTO;
import it.polimi.ingsw.dtos.LobbyStatusDTO;
import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.model.cards.OfferCard;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Session;
import it.polimi.ingsw.view.gui.modals.MessageModal;
import it.polimi.ingsw.view.gui.modals.Modal;
import it.polimi.ingsw.view.gui.screens.BoardScreen;
import it.polimi.ingsw.view.gui.screens.EndScreen;
import it.polimi.ingsw.view.gui.screens.IntroScreen;
import it.polimi.ingsw.view.gui.screens.LobbySelectScreen;
import it.polimi.ingsw.view.gui.screens.LobbyStatusScreen;
import it.polimi.ingsw.view.gui.screens.LoginScreen;
import it.polimi.ingsw.view.gui.utils.GUICommons;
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
import it.polimi.ingsw.utils.AssetResolver;

public class GUIView extends Application implements ViewInterface {
    private volatile Pane currentScreen;
    private StackPane content;
    private Stage primaryStage;
    private Player me;

    private HashMap<String, Card> cards;
    private List<OfferCard> path;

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
        String bgPath = AssetResolver.getPath("ui.background");
        ImageView background = GUICommons.createBackground(bgPath != null ? bgPath : "proprietary/ui/animated_background.gif", 1280, 720);

        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());

        root.getChildren().addAll(background, content);

        primaryStage.setScene(GUICommons.createScene(root, 1280, 720));
        primaryStage.setFullScreen(true);
        primaryStage.setFullScreenExitHint("");
        primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        root.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.F11)
                primaryStage.setFullScreen(!primaryStage.isFullScreen());
        });

        primaryStage.setOnCloseRequest(e -> {
            Platform.exit();
            System.exit(0);
        });

        String iconPath = AssetResolver.getPath("ui.icon");
        primaryStage.getIcons().add(new Image(GUICommons.resourceUrl(iconPath != null ? iconPath : "proprietary/ui/icon.png")));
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
        new Thread(() -> {
            while (currentScreen == null || !currentScreen.getClass().equals(EndScreen.class) || !((EndScreen) currentScreen).hasFinished()) {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException ignored) {
                }
            }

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
                    } catch (InterruptedException ignored) {
                    }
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
                String cursorPath = AssetResolver.getPath("ui.cursor");
                Image cursorImage = new Image(GUICommons.resourceUrl(cursorPath != null ? cursorPath : "proprietary/cursors/cursor.png"), 32, 32, true, true);
                ImageCursor customCursor = new ImageCursor(cursorImage, 0, 0);
                primaryStage.getScene().setCursor(customCursor);
            } catch (Exception e) {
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
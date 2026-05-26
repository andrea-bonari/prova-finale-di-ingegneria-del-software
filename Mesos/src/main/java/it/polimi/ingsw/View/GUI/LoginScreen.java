package it.polimi.ingsw.View.GUI;

import it.polimi.ingsw.Client.ClientController;
import it.polimi.ingsw.Network.client.Session;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public class LoginScreen extends Pane {
    private final ImageView background;
    private final TextField usernameField;
    private final GameButton loginButton;
    private Session session;
    private ClientController controller;

    public LoginScreen(Session session, ClientController controller) {
        this.session = session;
        this.controller = controller;
        setPrefSize(800, 600);
        background = GUICommons.createBackground("proprietary/animated_background.gif", 800, 600);
        getChildren().add(background);

        usernameField = GUICommons.createTextField("Enter your username", 200);
        usernameField.setLayoutX(300);
        usernameField.setLayoutY(250);
        getChildren().add(usernameField);

        loginButton = new GameButton(GuiAssets.url("proprietary/Start.png"));
        loginButton.setLayoutX(350);
        loginButton.setLayoutY(300);
        getChildren().add(loginButton);

        //make screen responsive
        GUICommons.makeGuiResponsive(this, background, usernameField, loginButton);
        widthProperty().addListener((obs, oldVal, newVal) -> {
            background.setFitWidth(newVal.doubleValue());
            usernameField.setLayoutX(newVal.doubleValue() / 2 - usernameField.getWidth() / 2);
            loginButton.setLayoutX(newVal.doubleValue() / 2 - loginButton.getWidth() / 2);
        });

        heightProperty().addListener((obs, oldVal, newVal) -> {
            background.setFitHeight(newVal.doubleValue());
            usernameField.setLayoutY(newVal.doubleValue() / 2 - usernameField.getHeight() / 2);
            loginButton.setLayoutY(newVal.doubleValue() / 2 + 20);
        });

        // set action for login button
        loginButton.setOnAction(e -> {
            try {
                String username = usernameField.getText();

                if (username.isEmpty()) {
                    return;
                }

                loginButton.setDisable(true);

                this.controller.setPendingUsername(username);
                this.session.setUsername(username);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    public void retry(Session session, ClientController controller) {
        this.session = session;
        this.controller = controller;

        loginButton.setDisable(false);

        usernameField.clear();

        TextField errorField = new TextField("Username already taken, please choose another one");
        errorField.setEditable(false);
        errorField.setLayoutX(300);
        errorField.setLayoutY(200);
        getChildren().add(errorField);
    }
}

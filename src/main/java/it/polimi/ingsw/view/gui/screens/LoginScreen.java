package it.polimi.ingsw.view.gui.screens;

import it.polimi.ingsw.client.ClientController;
import it.polimi.ingsw.network.client.Session;
import it.polimi.ingsw.view.gui.utils.GUICommons;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginScreen extends VBox implements Screen {
    private final TextField usernameField;
    private final Button loginButton;
    private Session session;
    private ClientController controller;

    public LoginScreen(Session session, ClientController controller) {
        super(20);
        this.session = session;
        this.controller = controller;

        setAlignment(Pos.CENTER);

        usernameField = GUICommons.createTextField("Enter your username", 200);
        usernameField.setMaxWidth(300);

        loginButton = GUICommons.createActionButton("Login");
        getChildren().addAll(usernameField, loginButton);

        // set action for login button
        usernameField.setOnAction(e -> loginButton.fire());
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
    }
}

package it.polimi.ingsw.View.GUI.Screens;

import it.polimi.ingsw.Client.ClientController;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.View.GUI.Utils.GUICommons;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginScreen extends VBox {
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
        getChildren().add(errorField);
    }
}

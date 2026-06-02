package it.polimi.ingsw.View.GUI;

import it.polimi.ingsw.Client.ClientController;
import it.polimi.ingsw.Network.client.Session;
import javafx.geometry.Pos;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginScreen extends VBox {
    private final TextField usernameField;
    private final GameButton loginButton;
    private Session session;
    private ClientController controller;

    public LoginScreen(Session session, ClientController controller) {
        this.session = session;
        this.controller = controller;

        setAlignment(Pos.CENTER);

        usernameField = GUICommons.createTextField("Enter your username", 200);
        usernameField.setMaxWidth(300);

        loginButton = new GameButton(GUICommons.url("proprietary/Start.png"));
        getChildren().addAll(usernameField, loginButton);

        //make screen responsive
		GUICommons.makeGuiResponsive(this, usernameField, loginButton);

		usernameField.layoutXProperty().bind(widthProperty().divide(2).subtract(usernameField.widthProperty().divide(2)));
		usernameField.layoutYProperty().bind(heightProperty().divide(2).add(-50));

		loginButton.layoutXProperty().bind(widthProperty().divide(2).subtract(loginButton.widthProperty().divide(2)));
		loginButton.layoutYProperty().bind(heightProperty().divide(2).add(0));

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

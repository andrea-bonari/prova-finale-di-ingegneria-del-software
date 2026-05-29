package it.polimi.ingsw.View.GUI;

import it.polimi.ingsw.Client.ClientController;
import it.polimi.ingsw.Network.client.Session;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

public class LoginScreen extends Pane {
    private final TextField usernameField;
    private final GameButton loginButton;
    private Session session;
    private ClientController controller;

    public LoginScreen(Session session, ClientController controller) {
        this.session = session;
        this.controller = controller;
		setPrefSize(1920,1080);

        usernameField = GUICommons.createTextField("Enter your username", 200);
        getChildren().add(usernameField);

        loginButton = new GameButton(GuiAssets.url("proprietary/Start.png"));
        getChildren().add(loginButton);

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
        errorField.setLayoutX(300);
        errorField.setLayoutY(200);
        getChildren().add(errorField);
    }
}

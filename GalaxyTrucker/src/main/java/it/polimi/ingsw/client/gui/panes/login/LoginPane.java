package it.polimi.ingsw.client.gui.panes.login;

import it.polimi.ingsw.client.gui.GameClientController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class LoginPane extends VBox {
    private Button playButton;
    private Button exitButton;
    private Button creditsButton;

    private TextField usernameField;
    private TextField ipField;
    private TextField portField;
    private Label messageLabel;

    private TextField nicknameField;

    public LoginPane() {
        this.setAlignment(Pos.CENTER);
        this.setSpacing(10);
        this.setPadding(new Insets(50));
        this.setStyle("-fx-background-color: #2c3e50;");

        Label titleLabel = new Label("Space Adventures - Login");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-text-fill: #ecf0f1; -fx-font-weight: bold;");

        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(10);
        inputGrid.setVgap(10);
        inputGrid.setAlignment(Pos.CENTER);

        Label usernameLabel = new Label("Nickname:");
        usernameLabel.setStyle("-fx-text-fill: #ecf0f1;");
        usernameField = new TextField();
        usernameField.setPromptText("Enter your nickname");
        usernameField.setStyle("-fx-background-color: #34495e; -fx-text-fill: #ecf0f1; -fx-prompt-text-fill: #bdc3c7;");

        Label ipLabel = new Label("Server IP:");
        ipLabel.setStyle("-fx-text-fill: #ecf0f1;");
        ipField = new TextField("127.0.0.1"); // Default per test
        ipField.setPromptText("Enter server IP");
        ipField.setStyle("-fx-background-color: #34495e; -fx-text-fill: #ecf0f1; -fx-prompt-text-fill: #bdc3c7;");

        Label portLabel = new Label("Port:");
        portLabel.setStyle("-fx-text-fill: #ecf0f1;");
        portField = new TextField("12345"); // Default per test
        portField.setPromptText("Enter server port");
        portField.setStyle("-fx-background-color: #34495e; -fx-text-fill: #ecf0f1; -fx-prompt-text-fill: #bdc3c7;");

        Label exitLabel = new Label("Exit");
        exitLabel.setStyle("-fx-text-fill: #ecf0f1;");
        exitButton = new Button(exitLabel.getText());
        exitButton.setStyle("-fx-background-color: #c0392b; -fx-text-fill: #ecf0f1; -fx-font-size: 14px;");

        inputGrid.addRow(0, usernameLabel, usernameField);
        inputGrid.addRow(1, ipLabel, ipField);
        inputGrid.addRow(2, portLabel, exitButton);

        messageLabel = new Label("");
        messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14px;");

        exitButton.setOnMouseClicked(event -> GameClientController.handleExitRequest());

        this.getChildren().addAll(titleLabel, inputGrid, exitButton);
    }
}

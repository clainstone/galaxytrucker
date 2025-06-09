package it.polimi.ingsw.client.gui;

import javafx.application.Application;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MainApp extends Application {

  private static String[] mainArgs;

    private static final Logger log = LogManager.getLogger(MainApp.class);

    public static void main(String[] args) {
        mainArgs = args;
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Galaxy Trucker");
        try {
            GameClientController.start(primaryStage, mainArgs[0], Integer.parseInt(mainArgs[1]));
            primaryStage.show();
        }
        catch (NumberFormatException e){
            throw new IllegalArgumentException("Invalid port number");
        }
    }
}

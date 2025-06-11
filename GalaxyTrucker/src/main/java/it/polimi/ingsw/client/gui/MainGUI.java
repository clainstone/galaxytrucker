package it.polimi.ingsw.client.gui;

import javafx.application.Application;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MainGUI extends Application {

  private static String[] mainArgs;

    private static final Logger log = LogManager.getLogger(MainGUI.class);

    public static void main(String[] args) {
        mainArgs = args;
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Galaxy Trucker");
        try {
            GUIClientController.getInstance().start(primaryStage, mainArgs[0], Integer.parseInt(mainArgs[1]));
            primaryStage.show();
        }
        catch (NumberFormatException e){
            System.err.println("Invalid port number. Please try again.");
        }
    }
}

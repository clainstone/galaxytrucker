package it.polimi.ingsw.client.gui;

import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import javafx.stage.Stage;

import java.util.function.Consumer;


public class GameClientController {

    private static Stage primaryStage;
    private static NetworkManager networkManager;

    private GameClientController(){

    }

    public static void start(Stage primary, String ip, int port){
        primaryStage = primary;
        StageManager.start(primaryStage);
        GameViewModel.start();
        networkManager = new NetworkManager(ip, port);
    }


    public static void handleExitRequest() {
        System.out.println("Application exit requested. Initiating shutdown sequence...");
        Consumer<Boolean> callback = (confirmed) -> {
            if (confirmed) {
                exit(primaryStage);
            }
        };
        StageManager.showConfirmationDialog("Exit", "Are you sure you want to exit?", callback);
    }

    private static void exit(Stage primaryStage){
        StageManager.closeStages();
        primaryStage.close();
        System.exit(0);
    }

    public static void notifyError(String text){


    }

}

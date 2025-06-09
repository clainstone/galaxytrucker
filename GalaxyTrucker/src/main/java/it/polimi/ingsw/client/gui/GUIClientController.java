package it.polimi.ingsw.client.gui;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.ClientController;
import it.polimi.ingsw.client.CommandRegistry;
import it.polimi.ingsw.client.NetworkManager;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import javafx.stage.Stage;

import java.util.function.Consumer;


public class GUIClientController implements ClientController {

    private static Stage primaryStage;
    private static NetworkManager networkManager;

    private GUIClientController(){

    }

    public static void start(Stage primary, String ip, int port){
        primaryStage = primary;
        StageManager.start(primaryStage);
        GameViewModel.start();
       // networkManager = new NetworkManager(ip, port,this);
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

    @Override
    public void notifyError(String text){


    }

    @Override
    public void displayUpdate(String prompt, PlayerStateName playerStateName, CommandRegistry remoteCommandRegistry, StatusCode statusCode, Integer messageID) {

    }

    @Override
    public String getNickname() {
        return "";
    }

}

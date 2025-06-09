package it.polimi.ingsw.client.gui;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.ClientController;
import it.polimi.ingsw.client.CommandRegistry;
import it.polimi.ingsw.client.NetworkManager;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.NetworkTechnology;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.util.function.Consumer;


public class GUIClientController implements ClientController {

    private static GUIClientController instance;
    private static Stage primaryStage;
    private static NetworkManager networkManager;
    private String nickname;

    private GUIClientController(){

    }

    public static GUIClientController getInstance(){
        if(instance == null){
            instance = new GUIClientController();
        }
        return instance;
    }

    public static void start(Stage primary, String ip, int port){
        primaryStage = primary;
        networkManager = new NetworkManager(ip, port,getInstance());
        instance = new GUIClientController();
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

    public void chooseNetworkTechnology(int network){
       try {
           switch (network) {
               case 1:
                   networkManager.updateNetworkTechnology(NetworkTechnology.RMI);
                   break;
               case 2:
                   networkManager.updateNetworkTechnology(NetworkTechnology.SOCKET);
                   break;
           }
       }
       catch (NotBoundException | IOException e){
           notifyError(LogUtils.get(EventType.SERVER_ERROR));
       }
    }

    public void connect(InputCommand command)  {
        try {
            networkManager.connect(command);
        } catch (IOException | NotBoundException | InterruptedException e) {
            notifyError(LogUtils.get(EventType.SERVER_ERROR));
        }
    }

    public void reconnect(InputCommand command)  {
        try {
            networkManager.reconnect(command);
        } catch (IOException | NotBoundException e) {
            notifyError(LogUtils.get(EventType.SERVER_ERROR));
        }
    }

    public void execute(InputCommand inputCommand) {
        try {
            networkManager.execute(inputCommand);
        } catch (IOException | NotBoundException e) {
            notifyError(LogUtils.get(EventType.SERVER_ERROR));
        }
    }

    public void disconnect(InputCommand command){
        try {
            networkManager.disconnect(command);
        } catch (IOException | NotBoundException e) {
            notifyError(LogUtils.get(EventType.SERVER_ERROR));
        }
    }

    @Override
    public void notifyError(String text){

    }

    @Override
    public void displayUpdate(String prompt, PlayerStateName playerStateName, CommandRegistry remoteCommandRegistry, StatusCode statusCode, Integer messageID) {

    }

    @Override
    public String getNickname() {
       return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
}

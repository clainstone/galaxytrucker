package it.polimi.ingsw.client.gui;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.*;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.request.RequestsRegistry;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.viewmodel.eventregistry.EventRegistryViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.network.NetworkTechnology;
import it.polimi.ingsw.utils.EventRegistry;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.NotBoundException;

/**
 * GUIClientController is a singleton class responsible for managing the GUI-based client controller.
 * It handles user interactions, network connections, state updates, and error or informational messages.
 * This class implements the ClientController interface to handle client-specific functionality.
 */
public class GUIClientController implements ClientController {

    private static GUIClientController instance;
    private Stage primaryStage;
    private NetworkManager networkManager;
    private String nickname;
    private ObjectProperty<PlayerStateName> currentState;

/*================================CONSTRUCTORS AREA==================================*/
    private GUIClientController() {

    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void start(Stage primary, String ip, int port) {
        primaryStage = primary;
        currentState = new SimpleObjectProperty<>();
        LocalModelUpdater.start(this);
        networkManager = new NetworkManager(ip, port, getInstance());
        GameViewModel.start();

        StageManager.getInstance().start(primaryStage);
    }

    public void activateStateActionsListener() {
        StateActionHandler.getInstance();
    }

    public void exit() {
        try {
            primaryStage.getScene().getWindow().hide();
            Platform.exit();
            System.exit(0);
        } catch (Exception ignored) {
        }
    }

    public void chooseNetworkTechnology(int network) {
        try {
            switch (network) {
                case 1:
                    networkManager.updateNetworkTechnology(NetworkTechnology.RMI);
                    break;
                case 2:
                    networkManager.updateNetworkTechnology(NetworkTechnology.SOCKET);
                    break;
            }
        } catch (NotBoundException | IOException e) {
            notifyError(LogUtils.get(EventType.SERVER_ERROR));
        }
    }

    public void connect(InputCommand command) {
        try {
            networkManager.connect(command);
        } catch (IOException | NotBoundException | InterruptedException e) {
            notifyError(LogUtils.get(EventType.SERVER_ERROR));
        }
    }

    public void reconnect(InputCommand command) {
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

    public void disconnect(InputCommand command) {
        try {
            networkManager.disconnect(command);
        } catch (IOException | NotBoundException e) {
            notifyError(LogUtils.get(EventType.SERVER_ERROR));
        }
    }

    public void notifyInfo(String text) {
        StageManager.getInstance().showInfo(text);
    }

    public void reset() {
        nickname = null;
        LocalModel.getInstance().reset();
        GameViewModel.getInstance().reset();
        EventRegistryViewModel.getInstance().reset();
    }

/*================================GETTERS AREA==================================*/
    public static GUIClientController getInstance() {
        if (instance == null) {
            instance = new GUIClientController();
        }
        return instance;
    }

    public ObjectProperty<PlayerStateName> getCurrentState() {
        return currentState;
    }

//*================================SETTERS AREA==================================*/
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void notifyError(String text) {
        StageManager.getInstance().showError(text);
    }

    /**
     * Updates the display of the client application based on the given parameters.
     *
     * @param prompt                A string message to be displayed as an information or error notification.
     * @param playerStateName       The current state of the player, which updates the client's state display.
     * @param remoteCommandRegistry The registry containing remote commands associated with the update.
     * @param statusCode            The status code of the update, used to determine success or error scenarios.
     * @param messageID             An identifier for the message or request being updated, enabling linking to specific requests.
     * @param timerTrigger          A boolean indicating whether a timer-related event has occurred, triggering corresponding actions.
     */
    @Override
    public void displayUpdate(String prompt, PlayerStateName playerStateName, CommandRegistry remoteCommandRegistry, StatusCode statusCode, Integer messageID, Boolean timerTrigger) {

        //This is necessary to avoid race conditions. It's necessary to clone the local model to avoid
        //conflicts in JavaFx thread
        Game gameClone;
        EventRegistry eventRegistryClone;
        if (LocalModel.getInstance().getGame() != null) {
            gameClone = LocalModel.getInstance().getGame().clone();
        } else {
            gameClone = null;
        }
        if (LocalModel.getInstance().getEventRegistry() != null) {
            eventRegistryClone = LocalModel.getInstance().getEventRegistry().clone();
        } else {
            eventRegistryClone = null;
        }
        Platform.runLater(() -> {
            GameViewModel.getInstance().updateFromModel(gameClone);
            EventRegistryViewModel.getInstance().updateFromModel(eventRegistryClone);
            if (statusCode != null && messageID != null) {
                Request request = RequestsRegistry.getInstance().getRequest(messageID);
                if (request != null) request.setStatusCodeProperty(statusCode);
            }
            if (prompt != null) {

                if (statusCode != null) {
                    if (statusCode.equals(StatusCode.OK)) {
                        notifyInfo(prompt);
                    } else notifyError(prompt);
                } else notifyInfo(prompt);
            }
            if (playerStateName != null) {
                currentState.set(playerStateName);
            }
            if (timerTrigger != null && timerTrigger) {
                System.out.println("Timer triggered in GUI client controller");
                StageManager.getInstance().triggerTimer();
            }
        });

    }

    @Override
    public String getNickname() {
        return nickname;
    }
}

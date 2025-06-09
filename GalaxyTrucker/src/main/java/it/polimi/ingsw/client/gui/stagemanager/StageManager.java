package it.polimi.ingsw.client.gui.stagemanager;

import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.client.gui.panes.login.LoginView;
import it.polimi.ingsw.client.gui.panes.View;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.function.Consumer;

public class StageManager {

    private final static HashMap<StageNames, Direction> stagesPositions = new HashMap<>();
    private final static HashMap<StageNames, View> stages = new HashMap<>();
    private static Stage primaryStage;
    private static View currentView;

    public static void start(Stage primary) {
        primaryStage = primary;
        LoginView loginView = new LoginView();
        stages.put(StageNames.LOGIN_STAGE, loginView);
        currentView = loginView;
        primaryStage.setScene(new Scene(loginView.getRoot()));
    }

    //TODO logica di transizione tra diversi stage


    public static void showConfirmationDialog(String title, String message, Consumer<Boolean> confirmListener) {
        currentView.showConfirmationDialog(title, message, confirmListener);
    }

    public static void closeStages() {

    }


}

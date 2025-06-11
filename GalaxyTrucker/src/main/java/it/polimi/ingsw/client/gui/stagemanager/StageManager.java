package it.polimi.ingsw.client.gui.stagemanager;

import it.polimi.ingsw.client.gui.DynamicPane;
import it.polimi.ingsw.client.gui.panes.login.LoginPane;
import it.polimi.ingsw.model.Card.Direction;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.function.Consumer;

public class StageManager {

    private static StageManager instance;

    private HashMap<StageNames, Direction> stagesPositions = new HashMap<>();
    private HashMap<StageNames, DynamicPane> stages = new HashMap<>();
    private Stage primaryStage;
    private DynamicPane currentView;

    private StageManager() {}

    public static StageManager getInstance() {
        if(instance == null)
            instance = new StageManager();
        return instance;
    }

    public void start(Stage primary) {
        primaryStage = primary;
        LoginPane loginPane = new LoginPane();
        stages.put(StageNames.LOGIN_STAGE, loginPane);
        currentView = loginPane;
        Scene scene = new Scene(loginPane, 600, 600);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        primaryStage.setScene(scene);
    }

    //TODO logica di transizione tra diversi stage


    public void showConfirmationDialog(String title, String message, Consumer<Boolean> confirmListener) {
        //TODO finire
    }

    public void closeStages() {

    }

    public synchronized DynamicPane getCurrentPane(){
        return currentView;
    }


}

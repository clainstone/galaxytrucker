package it.polimi.ingsw.client.gui.stagemanager;

import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.DynamicPane;
import it.polimi.ingsw.client.gui.panes.flightboard.FlightBoardPane;
import it.polimi.ingsw.client.gui.panes.login.LoginPane;
import it.polimi.ingsw.model.Card.Direction;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.HashMap;

public class StageManager {

    private static final double ANIMATION_DURATION = 200;

    private static StageManager instance;
    private HashMap<StageNames, DynamicPane> stages = new HashMap<>();
    private Stage primaryStage;
    private DynamicPane currentPane;

    private StageManager() {
    }

    public static StageManager getInstance() {
        if (instance == null)
            instance = new StageManager();
        return instance;
    }

    public void start(Stage primary) {
        Platform.runLater(()->{
            StackPane rootContainer = new StackPane();
            primaryStage = primary;
            //primaryStage.setMinHeight(720);
            //primaryStage.setMinWidth(1270);
            //primaryStage.setMaxHeight(1080);
            //primaryStage.setMaxWidth(1920);
            LoginPane loginPane = new LoginPane();
            stages.put(StageNames.LOGIN_STAGE, loginPane);
            currentPane = loginPane;

            rootContainer.getChildren().add(loginPane);

            Scene scene = new Scene(rootContainer, 800, 400);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            primaryStage.setScene(scene);
        });
    }

    //TODO logica di transizione tra diversi stage


    public void createOtherStages() {
        stages.put(StageNames.FLIGHT_BOARD_STAGE, new FlightBoardPane());
    }

    public void showStage(StageNames stageName, Direction direction) {
        DynamicPane nextPane = stages.get(stageName);

        if (nextPane != null) {
            Pane rootContainer = (Pane) primaryStage.getScene().getRoot();

            if (currentPane == null) {
                rootContainer.getChildren().add((Pane) nextPane);
                currentPane = nextPane;
                return;
            }

            rootContainer.getChildren().add((Pane) nextPane);

            TranslateTransition leavingTransition = currentPane.translate(direction, true);
            TranslateTransition arrivingTransition = nextPane.translate(direction, false);

            ParallelTransition parallelTransition = new ParallelTransition(leavingTransition, arrivingTransition);
            parallelTransition.setCycleCount(1);
            parallelTransition.setAutoReverse(false);

            parallelTransition.setOnFinished(event -> {
                rootContainer.getChildren().remove((Pane) leavingTransition.getNode());
                currentPane = nextPane;
            });

            parallelTransition.play();
        } else {
            throw new IllegalArgumentException("Stage (Pane) not found for name: " + stageName);
        }
    }

    public void closeStages() {

    }

    public TranslateTransition translateTransition(Node node, Direction direction, boolean wasCurrentPane) {
        TranslateTransition transition = new TranslateTransition(new Duration(AppConstants.TRANSLATE_TRANSITION_DURATION), node);
        Stage primaryStage = StageManager.getInstance().getPrimaryStage();
        int width = (int) primaryStage.getWidth();
        int height = (int) primaryStage.getHeight();
        if (wasCurrentPane) {
            int fromX = (int) node.getTranslateX();
            int fromY = (int) node.getTranslateY();
            transition.setFromX(fromX);
            transition.setFromY(fromY);
            switch (direction) {
                case LEFT -> {
                    transition.setToX(-width);
                    transition.setToY(fromY);
                }
                case TOP -> {
                    transition.setToX(fromX);
                    transition.setToY(-height);
                }
                case RIGHT -> {
                    transition.setToX(width);
                    transition.setToY(fromY);
                }
                case BOTTOM -> {
                    transition.setToX(fromX);
                    transition.setToY(height);
                }
            }
        } else {
            transition.setToX(0);
            transition.setToY(0);
            switch (direction) {
                case LEFT -> {
                    transition.setFromX(width);
                    transition.setFromY(0);
                }
                case TOP -> {
                    transition.setFromX(0);
                    transition.setFromY(height);
                }
                case RIGHT -> {
                    transition.setFromX(-width);
                    transition.setFromY(0);
                }
                case BOTTOM -> {
                    transition.setFromX(0);
                    transition.setFromY(-height);
                }
            }
        }
        return transition;
    }


    public void resetLoginStage(){
        LoginPane loginPane = new LoginPane();
        stages.put(StageNames.LOGIN_STAGE, loginPane);


        //TODO mouse position transitions listeners
    }


    public synchronized DynamicPane getCurrentPane() {
        return currentPane;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public double getSceneWidth() {
        return primaryStage.getScene().getWidth();
    }

    public double getSceneHeight() {
        return primaryStage.getScene().getHeight();
    }

    public ReadOnlyDoubleProperty sceneWidthProperty() {
        return primaryStage.getScene().widthProperty();
    }

    public ReadOnlyDoubleProperty sceneHeightProperty() {
        return primaryStage.getScene().heightProperty();
    }

    public void showError(String text) {
        if (currentPane != null) currentPane.showError(text);
    }

    public void showInfo(String text) {
        if (currentPane != null) currentPane.showInfo(text);
    }


}

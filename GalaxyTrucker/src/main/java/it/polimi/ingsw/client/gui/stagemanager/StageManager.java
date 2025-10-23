package it.polimi.ingsw.client.gui.stagemanager;

import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.GUIClientController;
import it.polimi.ingsw.client.gui.panes.componentpool.ComponentPoolPane;
import it.polimi.ingsw.client.gui.panes.componentpool.HeapPaneType;
import it.polimi.ingsw.client.gui.panes.debug.DebugPane;
import it.polimi.ingsw.client.gui.panes.finalresult.FinalResultPane;
import it.polimi.ingsw.client.gui.panes.flightboard.FlightBoardPane;
import it.polimi.ingsw.client.gui.panes.login.LoginPane;
import it.polimi.ingsw.client.gui.panes.ship.ButtonType;
import it.polimi.ingsw.client.gui.panes.ship.ShipPane;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.model.Card.Direction;
import javafx.animation.Animation;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * The StageManager class is responsible for managing and displaying
 * different stages in the application. It handles stage transitions,
 * aspect ratio setup, positioning, mouse interaction setup, and other
 * stage-related behaviors. This is implemented as a singleton to ensure
 * a single instance is used throughout the application.
 */
public class StageManager {

    private static final double ANIMATION_DURATION = 200;
    private static StageManager instance;
    private final boolean CUSTOM_MODE_ENABLED = false;
    private final double ASPECT_RATIO = 16.0 / 9.0;
    private final HashMap<StageNames, Node> stages = new HashMap<>();
    private final double EDGE_TRESHOLD_PERCENTAGE = 0.02;
    private final double EDGE_RECOGNITION_PERCENTAGE = 0.25;
    private Stage primaryStage;
    private Node currentPane;
    private StageNames currentStageName;
    private HashMap<StageNames, HashMap<Direction, StageNames>> stagePositions;
    private boolean changing = false;
    private EventHandler<MouseEvent> mouseHandler;
    private ParallelTransition currentTransition = new ParallelTransition();


/*================================CONSTRUCTORS AREA==================================*/
    private StageManager() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void start(Stage primary) {
        Platform.runLater(() -> {
            StackPane rootContainer = new StackPane();
            setUpWallpaper(rootContainer);
            primaryStage = primary;
            LoginPane loginPane = new LoginPane();
            stages.put(StageNames.LOGIN_STAGE, loginPane);
            currentPane = stages.get(StageNames.LOGIN_STAGE);
            currentStageName = StageNames.LOGIN_STAGE;
            rootContainer.getChildren().add((Node) stages.get(StageNames.LOGIN_STAGE));
            Scene scene = new Scene(rootContainer, 800, 400);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            primaryStage.setScene(scene);
        });
    }

    public void createOtherStages() {
        ArrayList<String> nickList = GameViewModel.getInstance().getAllPlayersNick();
        //-----Ship stages creation-----
        stages.put(StageNames.FLIGHT_BOARD_STAGE, new FlightBoardPane());
        stages.put(StageNames.MY_SHIP_STAGE, new ShipPane(GUIClientController.getInstance().getNickname()));
        nickList.remove(GUIClientController.getInstance().getNickname());
        for (String nick : nickList) {
            if (nickList.indexOf(nick) == 0) stages.put(StageNames.FIRST_OPPONENT_SHIP, new ShipPane(nick));
            else if (nickList.indexOf(nick) == 1) stages.put(StageNames.SECOND_OPPONENT_SHIP, new ShipPane(nick));
            else if (nickList.indexOf(nick) == 2) stages.put(StageNames.THIRD_OPPONENT_SHIP, new ShipPane(nick));
        }

        stages.put(StageNames.COVERED_TILES_STAGE, new ComponentPoolPane(HeapPaneType.COVERED_COMPONENT_POOL));
        stages.put(StageNames.UNCOVERED_TILES_STAGE, new ComponentPoolPane(HeapPaneType.UNCOVERED_COMPONENT_POOL));
        stages.put(StageNames.MY_SHIP_DISCARD, new ComponentPoolPane(HeapPaneType.SHIP_DISCARD));
        if (CUSTOM_MODE_ENABLED) stages.put(StageNames.DEBUG, new DebugPane());

        setStagePositions();
        createMousePositionListeners();
    }

    /**
     * Displays the specified stage by performing a transition from the current stage
     * to the next stage in the given direction. If no current stage is set, it directly
     * displays the next stage without animation. Handles updating the current pane and
     * stage references, and resets or creates mouse listeners as needed.
     *
     * @param nextStage the name of the stage to be displayed
     * @param direction the direction in which the current pane should move during the transition
     */
    public void showStage(StageNames nextStage, Direction direction) {
        if (currentStageName != nextStage && currentTransition != null && !(currentTransition.getStatus() == Animation.Status.RUNNING)) {
            Node nextPane = stages.get(nextStage);
            nextPane.setVisible(true);
            if (nextPane != null) {
                Pane rootContainer = (Pane) primaryStage.getScene().getRoot();
                if (currentPane == null) {
                    if (!rootContainer.getChildren().contains(nextPane)) {
                        rootContainer.getChildren().add(nextPane);
                    }
                    currentStageName = nextStage;
                    currentPane = nextPane;
                    return;
                }
                if (!rootContainer.getChildren().contains(nextPane)) {
                    rootContainer.getChildren().add(nextPane);
                }
                TranslateTransition leavingTransition = translateTransition(currentPane, direction, true);
                TranslateTransition arrivingTransition = translateTransition(nextPane, direction, false);
                currentTransition = new ParallelTransition(leavingTransition, arrivingTransition);
                currentTransition.setCycleCount(1);
                currentTransition.setAutoReverse(false);
                currentTransition.setOnFinished(event -> {
                    leavingTransition.getNode().setVisible(false);
                    currentStageName = nextStage;
                    currentPane = nextPane;
                    createMousePositionListeners();
                });
                resetMousePositionListeners();
                currentTransition.play();
            } else {
                throw new IllegalArgumentException("Stage (Pane) not found for name: " + nextStage);
            }
        }
    }

    public void resetLoginStage() {
        stages.clear();
        LoginPane loginPane = new LoginPane();
        stages.put(StageNames.LOGIN_STAGE, loginPane);
        resetMousePositionListeners();
    }

    public ReadOnlyDoubleProperty sceneWidthProperty() {
        return primaryStage.getScene().widthProperty();
    }

    public ReadOnlyDoubleProperty sceneHeightProperty() {
        return primaryStage.getScene().heightProperty();
    }

    public void showError(String text) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.initModality(Modality.NONE);
        alert.setContentText(text);
        alert.show();
    }

    public void showInfo(String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initModality(Modality.NONE);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.show();
    }

    public void activateRocketPositionSelection() {
        if (stages.containsKey(StageNames.FLIGHT_BOARD_STAGE)) {
            FlightBoardPane flightBoardPane = (FlightBoardPane) stages.get(StageNames.FLIGHT_BOARD_STAGE);
            flightBoardPane.activateRocketPositionSelection();
        }
    }

    public void deactivateRocketPositionSelection() {
        if (stages.containsKey(StageNames.FLIGHT_BOARD_STAGE)) {
            FlightBoardPane flightBoardPane = (FlightBoardPane) stages.get(StageNames.FLIGHT_BOARD_STAGE);
            flightBoardPane.resetRocketPositionSelection();
        }
    }

    public void hideSmallDecks() {
        if (stages.containsKey(StageNames.FLIGHT_BOARD_STAGE)) {
            FlightBoardPane flightBoardPane = (FlightBoardPane) stages.get(StageNames.FLIGHT_BOARD_STAGE);
            flightBoardPane.hideSmallDecks();
        }
    }

    public void removeShipClickActions() {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.removeShipClickActions();
        }
    }

    public void removeHeapPanesClickActions() {
        if (stages.containsKey(StageNames.COVERED_TILES_STAGE)) {
            ComponentPoolPane componentPoolPane = (ComponentPoolPane) stages.get(StageNames.COVERED_TILES_STAGE);
            componentPoolPane.removeClickActions();
        }
        if (stages.containsKey(StageNames.UNCOVERED_TILES_STAGE)) {
            ComponentPoolPane componentPoolPane = (ComponentPoolPane) stages.get(StageNames.UNCOVERED_TILES_STAGE);
            componentPoolPane.removeClickActions();
        }
        if (stages.containsKey(StageNames.MY_SHIP_DISCARD)) {
            ComponentPoolPane componentPoolPane = (ComponentPoolPane) stages.get(StageNames.MY_SHIP_DISCARD);
            componentPoolPane.removeClickActions();
        }
    }

    public void activateDeleteClickActions() {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.activateDeleteClickActions();
        }
    }

    public void hideShipButtons() {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.hideShipButtons();
        }
    }

    public void showCrewBottomBar() {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.showCrewBottomBar();
        }
    }

    public void showShipButton(ButtonType buttonType) {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.showButton(buttonType);
        }
    }

    public void activateShipPopulateActions() {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.activateShipPopulateActions();
        }
    }

    public void hideBottomBar() {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.hideBottomBar();
        }
    }

    public void showPlanetBottomBar() {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.showPlanetBottomBar();
        }
    }

    public void showGoodsToLoad() {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.showGoodsToLoad();
            shipPane.activateMoveGoodsActions();
        }
    }

    public void activateActivateActions() {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.activateActivateActions();
        }
    }

    public void showChoiceButtons() {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.showChoiceButtons();
        }
    }

    public void activateRemoveGoodsActions() {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.activateRemoveGoodsActions();
        }
    }

    public void activateChooseClickActions() {
        if (stages.containsKey(StageNames.MY_SHIP_STAGE)) {
            ShipPane shipPane = (ShipPane) stages.get(StageNames.MY_SHIP_STAGE);
            shipPane.activateChooseClickActions();
        }
    }

    public void triggerTimer() {
        if (stages.containsKey(StageNames.FLIGHT_BOARD_STAGE)) {
            FlightBoardPane flightBoardPane = (FlightBoardPane) stages.get(StageNames.FLIGHT_BOARD_STAGE);
            flightBoardPane.triggerTimer();
        }
    }

    public void showEndResults() {
        FinalResultPane finalResultPane = new FinalResultPane();
        finalResultPane.show();
    }

/*================================GETTERS AREA==================================*/
    public static StageManager getInstance() {
        if (instance == null) instance = new StageManager();
        return instance;
    }

    public synchronized Node getCurrentPane() {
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

//*================================SETTERS AREA==================================*/
    private void setUpAspectRatio(Stage stage) {
        stage.widthProperty().addListener((observable, oldValue, newValue) -> {
            if (!changing) {
                changing = true;
                double newHeight = newValue.doubleValue() / ASPECT_RATIO;
                stage.setHeight(newHeight);
                changing = false;
            }
        });
        stage.heightProperty().addListener((observable, oldValue, newValue) -> {
            if (!changing) {
                changing = true;
                double newWidth = newValue.doubleValue() * ASPECT_RATIO;
                stage.setWidth(newWidth);
                changing = false;
            }
        });
    }

    private void setUpWallpaper(Pane pane) {
        Image wallpaperImage = new Image(AppConstants.BACKGROUND_PATH);
        ImageView wallpaper = new ImageView(wallpaperImage);
        wallpaper.fitWidthProperty().bind(pane.widthProperty());
        wallpaper.fitHeightProperty().bind(pane.heightProperty());
        pane.getChildren().add(wallpaper);
    }

    /**
     * Configures the stage positions and their directional relationships.
     */
    private void setStagePositions() {
        stagePositions = new HashMap<>();

        HashMap<Direction, StageNames> tmp = new HashMap<>();
        tmp.put(Direction.BOTTOM, StageNames.MY_SHIP_STAGE);
        tmp.put(Direction.LEFT, StageNames.FIRST_OPPONENT_SHIP);
        if (GameViewModel.getInstance().getAllPlayersNick().size() >= 3)
            tmp.put(Direction.TOP, StageNames.SECOND_OPPONENT_SHIP);
        else tmp.put(Direction.TOP, null);
        if (GameViewModel.getInstance().getAllPlayersNick().size() >= 4)
            tmp.put(Direction.RIGHT, StageNames.THIRD_OPPONENT_SHIP);
        else tmp.put(Direction.RIGHT, null);
        stagePositions.put(StageNames.FLIGHT_BOARD_STAGE, tmp);

        //-----My ship-----
        tmp = new HashMap<>();
        tmp.put(Direction.TOP, StageNames.FLIGHT_BOARD_STAGE);
        tmp.put(Direction.RIGHT, StageNames.UNCOVERED_TILES_STAGE);
        tmp.put(Direction.BOTTOM, StageNames.MY_SHIP_DISCARD);
        tmp.put(Direction.LEFT, StageNames.COVERED_TILES_STAGE);
        stagePositions.put(StageNames.MY_SHIP_STAGE, tmp);

        //-----First opponent ship-----
        tmp = new HashMap<>();
        tmp.put(Direction.RIGHT, StageNames.FLIGHT_BOARD_STAGE);
        tmp.put(Direction.BOTTOM, null);
        tmp.put(Direction.LEFT, null);
        tmp.put(Direction.TOP, null);
        stagePositions.put(StageNames.FIRST_OPPONENT_SHIP, tmp);

        //-----Second opponent ship-----
        if (stages.containsKey(StageNames.SECOND_OPPONENT_SHIP)) {
            tmp = new HashMap<>();
            tmp.put(Direction.RIGHT, null);
            tmp.put(Direction.BOTTOM, StageNames.FLIGHT_BOARD_STAGE);
            tmp.put(Direction.LEFT, null);
            tmp.put(Direction.TOP, null);
            stagePositions.put(StageNames.SECOND_OPPONENT_SHIP, tmp);
        }

        //-----Third opponent ship-----
        if (stages.containsKey(StageNames.THIRD_OPPONENT_SHIP)) {
            tmp = new HashMap<>();
            tmp.put(Direction.RIGHT, null);
            tmp.put(Direction.BOTTOM, null);
            tmp.put(Direction.LEFT, StageNames.FLIGHT_BOARD_STAGE);
            tmp.put(Direction.TOP, null);
            stagePositions.put(StageNames.THIRD_OPPONENT_SHIP, tmp);
        }

        //-----Covered component pool-----
        if (stages.containsKey(StageNames.COVERED_TILES_STAGE)) {
            tmp = new HashMap<>();
            tmp.put(Direction.RIGHT, StageNames.MY_SHIP_STAGE);
            tmp.put(Direction.BOTTOM, null);
            tmp.put(Direction.LEFT, null);
            tmp.put(Direction.TOP, null);
            stagePositions.put(StageNames.COVERED_TILES_STAGE, tmp);
        }

        //-----Uncovered component pool-----
        if (stages.containsKey(StageNames.UNCOVERED_TILES_STAGE)) {
            tmp = new HashMap<>();
            tmp.put(Direction.RIGHT, null);
            tmp.put(Direction.TOP, null);
            tmp.put(Direction.BOTTOM, null);
            tmp.put(Direction.LEFT, StageNames.MY_SHIP_STAGE);
            stagePositions.put(StageNames.UNCOVERED_TILES_STAGE, tmp);
        }

        //-----Ship discard-----
        if (stages.containsKey(StageNames.MY_SHIP_DISCARD)) {
            tmp = new HashMap<>();
            tmp.put(Direction.TOP, StageNames.MY_SHIP_STAGE);
            tmp.put(Direction.RIGHT, null);
            if (CUSTOM_MODE_ENABLED) tmp.put(Direction.BOTTOM, StageNames.DEBUG);
            else tmp.put(Direction.BOTTOM, null);
            tmp.put(Direction.LEFT, null);
            stagePositions.put(StageNames.MY_SHIP_DISCARD, tmp);
        }

        if (CUSTOM_MODE_ENABLED) {
            //-----Debug-----
            if (stages.containsKey(StageNames.DEBUG)) {
                tmp = new HashMap<>();
                tmp.put(Direction.TOP, StageNames.MY_SHIP_DISCARD);
                tmp.put(Direction.RIGHT, null);
                tmp.put(Direction.BOTTOM, null);
                tmp.put(Direction.LEFT, null);
                stagePositions.put(StageNames.DEBUG, tmp);
            }
        }
    }

    /**
     * Initializes and sets up mouse position listeners for detecting cursor movement
     * near the edges of the application window. When the cursor is close to a specific
     * edge, a directional transition occurs to display the next stage associated with
     * that edge.
     */
    private void createMousePositionListeners() {
        Scene scene = primaryStage.getScene();

        mouseHandler = event -> {
            double mouseX = event.getX();
            double mouseY = event.getY();

            boolean nearLeft;
            boolean nearRight;
            boolean nearTop;
            boolean nearBottom;

            nearLeft = mouseX < scene.getWidth() * EDGE_TRESHOLD_PERCENTAGE
                    && mouseY > scene.getHeight() * EDGE_RECOGNITION_PERCENTAGE && mouseY < scene.getHeight() * (1 - EDGE_RECOGNITION_PERCENTAGE);

            nearRight = mouseX > scene.getWidth() * (1 - EDGE_TRESHOLD_PERCENTAGE)
                    && mouseY > scene.getHeight() * EDGE_RECOGNITION_PERCENTAGE && mouseY < scene.getHeight() * (1 - EDGE_RECOGNITION_PERCENTAGE);

            nearTop = mouseY < scene.getHeight() * EDGE_TRESHOLD_PERCENTAGE
                    && mouseX > scene.getWidth() * EDGE_RECOGNITION_PERCENTAGE && mouseX < scene.getWidth() * (1 - EDGE_RECOGNITION_PERCENTAGE);

            nearBottom = mouseY > scene.getHeight() * (1 - EDGE_TRESHOLD_PERCENTAGE)
                    && mouseX > scene.getWidth() * EDGE_RECOGNITION_PERCENTAGE && mouseX < scene.getWidth() * (1 - EDGE_RECOGNITION_PERCENTAGE);

            Direction direction = null;
            if (nearBottom) {
                direction = Direction.BOTTOM;
            } else if (nearTop) {
                direction = Direction.TOP;
            } else if (nearLeft) {
                direction = Direction.LEFT;
            } else if (nearRight) {
                direction = Direction.RIGHT;
            }

            if (direction != null) {
                HashMap<Direction, StageNames> currentStageDirections = stagePositions.get(currentStageName);
                StageNames nextStage = currentStageDirections != null ? currentStageDirections.get(direction) : null;
                if (nextStage != null) {
                    showStage(nextStage, direction.opposite());
                }
            }
        };

        scene.addEventFilter(MouseEvent.MOUSE_MOVED, mouseHandler);
        scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, mouseHandler);
    }

    private void resetMousePositionListeners() {
        Scene scene = primaryStage.getScene();
        scene.removeEventFilter(MouseEvent.MOUSE_MOVED, mouseHandler);
        scene.removeEventFilter(MouseEvent.MOUSE_DRAGGED, mouseHandler);
    }

    private TranslateTransition translateTransition(Node node, Direction direction, boolean wasCurrentPane) {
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
}

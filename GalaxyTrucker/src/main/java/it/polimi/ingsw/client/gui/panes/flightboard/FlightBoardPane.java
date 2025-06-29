package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.GUIClientController;
import it.polimi.ingsw.client.gui.panes.Disposable;
import it.polimi.ingsw.client.gui.panes.button.RedSquaredExitButton;
import it.polimi.ingsw.client.gui.panes.button.StartButton;
import it.polimi.ingsw.client.gui.panes.deck.SmallDeckView;
import it.polimi.ingsw.client.gui.panes.ship.TimerCounter;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.stagemanager.StageNames;
import it.polimi.ingsw.client.gui.viewmodel.board.DiceViewModel;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightBoardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightRouteViewModel;
import it.polimi.ingsw.client.gui.viewmodel.deck.SmallDeckViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.model.Card.Direction;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FlightBoardPane extends StackPane implements Disposable {

    private static final Logger logger = LogManager.getLogger(FlightBoardPane.class);
    private static final double LAYER_SCALING_PERCENTAGE = 0.7;

    private final StackPane masterPane = new StackPane();

    private final Pane flightRouteOverlay = new Pane();
    private final Map<Node, Animation> activeTransitions = new ConcurrentHashMap<>();
    private StartingRocketBox startingRocketHBox;
    private FlightRoutePane flightRoutePane;
    private GameDeckPane gameDeckPane;
    private SmallDeckView firstDeckView;
    private SmallDeckView secondDeckView;
    private SmallDeckView thirdDeckView;
    private SmallDeckView fourthDeckView;
    private PlayerInfoBox playerInfoBox;
    private RedSquaredExitButton redSquaredExitButton;
    private StartButton startButton;
    private TimerPositionPanes timerPositionPanes;
    private GameLogPane gameLogPane;
    private Image flightRouteImage;
    private ImageView flightRouteImageView;
    private TimerCounter timerCounter;
    private ChangeListener<StatusCode> peekPileStatusCodeListener;
    private ChangeListener<Boolean> smallDeckDialogCloseListener;
    private ChangeListener<Boolean> toBeRemovedStartButtonCallback;
    private ChangeListener<Boolean> diceUpdated;

    public FlightBoardPane() {
        //this.setMinSize(1270, 720);
        //this.setPrefSize(1270, 720);
        //this.setMaxSize(1920, 1080);
        this.minWidthProperty().bind(StageManager.getInstance().sceneWidthProperty());
        this.maxWidthProperty().bind(StageManager.getInstance().sceneWidthProperty());
        this.minHeightProperty().bind(StageManager.getInstance().sceneHeightProperty());
        this.maxHeightProperty().bind(StageManager.getInstance().sceneHeightProperty());
        //setupWallpaper();
        setUpFlightRouteImage();
        setUpFlightRouteOverlay();
        setUpStartingRocketPanes();
        createFlightRoute();
        createGameDeck();
        createSmallDecks();
        createPlayerInfo();
        createExitButton();
        createStartButton();
        createTimerPositionPanes();
        createGameLogPane();
        this.getChildren().add(masterPane);
    }

    private void setupWallpaper() {
        Image wallpaperImage = new Image(AppConstants.BACKGROUND_PATH);
        ImageView wallpaper = new ImageView(wallpaperImage);
        wallpaper.fitWidthProperty().bind(this.widthProperty());
        wallpaper.fitHeightProperty().bind(this.heightProperty());
        this.getChildren().add(wallpaper);
    }

    private void setUpFlightRouteImage() {
        flightRouteImage = new Image(FlightRouteViewModel.getInstance().imagePathProperty().get());
        flightRouteImageView = new ImageView(flightRouteImage);
        flightRouteImageView.setPreserveRatio(false);
        flightRouteImageView.setSmooth(true);
        flightRouteImageView.setCache(true);
        flightRouteImageView.setMouseTransparent(true);
        flightRouteImageView.fitWidthProperty().bind(flightRouteOverlay.widthProperty());
        flightRouteImageView.fitHeightProperty().bind(flightRouteOverlay.heightProperty());

        flightRouteImageView.translateXProperty().bind(flightRouteOverlay.translateXProperty());
        flightRouteImageView.translateYProperty().bind(flightRouteOverlay.translateYProperty());

        masterPane.getChildren().add(flightRouteImageView);
    }

    private void setUpFlightRouteOverlay() {
        flightRouteOverlay.maxWidthProperty().bind(this.widthProperty().multiply(LAYER_SCALING_PERCENTAGE));
        flightRouteOverlay.maxHeightProperty().bind(this.heightProperty().multiply(LAYER_SCALING_PERCENTAGE));
        flightRouteOverlay.minWidthProperty().bind(this.widthProperty().multiply(LAYER_SCALING_PERCENTAGE));
        flightRouteOverlay.minHeightProperty().bind(this.heightProperty().multiply(LAYER_SCALING_PERCENTAGE));

        flightRouteOverlay.translateXProperty().bind(this.widthProperty().multiply(0.15));

        //flightRouteOverlay.setStyle("-fx-border-color: rgba(0, 0, 0, 0.5); -fx-border-width: 5");
        masterPane.getChildren().add(flightRouteOverlay);
    }

    private void setUpStartingRocketPanes() {
        StackPane stackPane = new StackPane();
        startingRocketHBox = new StartingRocketBox();
        if (GameViewModel.getInstance().isTrialProperty().get()) {
            System.out.println("Trial mode");
            stackPane.translateXProperty().bind(flightRouteOverlay.widthProperty().multiply(103.0 / 985));
            stackPane.translateYProperty().bind(flightRouteOverlay.heightProperty().multiply(83.0 / 546));
            stackPane.maxWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(98.0 / 985));
            stackPane.maxHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(53.0 / 546));
            stackPane.minWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(98.0 / 985));
            stackPane.minHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(53.0 / 546));
            StackPane.setAlignment(startingRocketHBox, Pos.CENTER);
        } else {
            stackPane.translateXProperty().bind(flightRouteOverlay.widthProperty().multiply(0.1137));
            stackPane.translateYProperty().bind(flightRouteOverlay.heightProperty().multiply(0.1596));
            stackPane.maxWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(0.085));
            stackPane.maxHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(0.073));
            stackPane.minWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(0.085));
            stackPane.minHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(0.073));
            StackPane.setAlignment(startingRocketHBox, Pos.CENTER);
        }

        stackPane.getChildren().add(startingRocketHBox);
        flightRouteOverlay.getChildren().add(stackPane);
    }

    private void createFlightRoute() {
        flightRoutePane = new FlightRoutePane();
        flightRoutePane.setPickOnBounds(false);
        flightRoutePane.maxWidthProperty().bind(flightRouteOverlay.widthProperty());
        flightRoutePane.maxHeightProperty().bind(flightRouteOverlay.heightProperty());
        flightRoutePane.minWidthProperty().bind(flightRouteOverlay.widthProperty());
        flightRoutePane.minHeightProperty().bind(flightRouteOverlay.heightProperty());
        StackPane.setAlignment(flightRoutePane, Pos.CENTER);
        flightRouteOverlay.getChildren().add(flightRoutePane);
    }

    private void createGameDeck() {
        gameDeckPane = new GameDeckPane();
        gameDeckPane.setPickOnBounds(false);
        if (GameViewModel.getInstance().isTrialProperty().get()) {
            gameDeckPane.translateXProperty().bind(flightRouteOverlay.widthProperty().multiply(487.0 / AppConstants.TRIAL_BOARD_WIDTH));
            gameDeckPane.translateYProperty().bind(flightRouteOverlay.heightProperty().multiply(195.0 / AppConstants.TRIAL_BOARD_HEIGHT));
            gameDeckPane.maxWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(250.0 / AppConstants.TRIAL_BOARD_WIDTH));
            gameDeckPane.maxHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(200.0 / AppConstants.TRIAL_BOARD_HEIGHT));
            gameDeckPane.minWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(250.0 / AppConstants.TRIAL_BOARD_WIDTH));
            gameDeckPane.minHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(200.0 / AppConstants.TRIAL_BOARD_HEIGHT));
            StackPane.setAlignment(gameDeckPane, Pos.CENTER);
        } else {
            gameDeckPane.translateXProperty().bind(flightRouteOverlay.widthProperty().multiply(543.0 / AppConstants.LEVEL_TWO_BOARD_WIDTH));
            gameDeckPane.translateYProperty().bind(flightRouteOverlay.heightProperty().multiply(234.0 / AppConstants.LEVEL_TWO_BOARD_HEIGHT));
            gameDeckPane.maxWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(250.0 / AppConstants.LEVEL_TWO_BOARD_WIDTH));
            gameDeckPane.maxHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(200.0 / AppConstants.LEVEL_TWO_BOARD_HEIGHT));
            gameDeckPane.minWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(250.0 / AppConstants.LEVEL_TWO_BOARD_WIDTH));
            gameDeckPane.minHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(200.0 / AppConstants.LEVEL_TWO_BOARD_HEIGHT));
            StackPane.setAlignment(gameDeckPane, Pos.CENTER);
        }
        gameDeckPane.setSpacing(40);
        gameDeckPane.setVisible(true);

        //TODO remove this
        //gameDeckPane.setStyle("-fx-border-color: red; -fx-border-width: 2;");
        flightRouteOverlay.getChildren().add(gameDeckPane);
    }


    private void createSmallDecks() {
        if (!GameViewModel.getInstance().isTrialProperty().get()) {

            TriConsumer<SmallDeckViewModel, Integer, SmallDeckView> onClickCallback = (smallDeckViewModel, ordinal, smallDeckView) -> {
                Request request = new Request();
                peekPileStatusCodeListener = (obs, oldVal, newVal) -> {
                    if (newVal == StatusCode.OK) {
                        request.getStatusCodeProperty().removeListener(peekPileStatusCodeListener);
                        hideSmallDeck(smallDeckView);
                        SmallDeckDialogPane smallDeckDialogPane = new SmallDeckDialogPane(smallDeckViewModel, ordinal);
                        smallDeckDialogCloseListener = (obs1, oldVal1, newVal1) -> {
                            smallDeckDialogPane.getDialogCloseProperty().removeListener(smallDeckDialogCloseListener);
                            showSmallDeck(smallDeckView);
                        };
                        smallDeckDialogPane.getDialogCloseProperty().addListener(smallDeckDialogCloseListener);
                        smallDeckDialogPane.showDialog();
                    }
                };
                request.getStatusCodeProperty().addListener(peekPileStatusCodeListener);
                CommandGenerator.getInstance().peekPileCommand(request, Integer.toString(ordinal));
            };

            TriConsumer<SmallDeckViewModel, Integer, SmallDeckView> forbiddenClickCallback = (smallDeckViewModel, ordinal, smallDeckView) -> {
                StageManager.getInstance().showError("You can't peek this deck");
            };


            //First small deck
            createSmallDeck(179.0, 517.0, 250.0 * 0.45, 200.0, 30, FlightBoardViewModel.getInstance().firstObservableDeckProperty().get(), onClickCallback, 1);

            //Second small deck
            createSmallDeck(760.0, 573, 250 * 0.45, 200, -35, FlightBoardViewModel.getInstance().secondObservableDeckProperty().get(), onClickCallback, 2);

            //Third small deck
            createSmallDeck(473, 612, 250 * 0.45, 200, 0, FlightBoardViewModel.getInstance().thirdObservableDeckProperty().get(), onClickCallback, 3);

            //Fourth small deck
            createSmallDeck(580, 30, 250 * 0.45, 200, 180, FlightBoardViewModel.getInstance().thirdObservableDeckProperty().get(), forbiddenClickCallback, 4);

        }
    }

    private void createSmallDeck(double translateX, double translateY, double width, double height, int rotation, SmallDeckViewModel model, TriConsumer<SmallDeckViewModel, Integer, SmallDeckView> onClickCallback, int ordinal) {
        SmallDeckView smallDeckView = new SmallDeckView(model);

        smallDeckView.translateXProperty().bind(flightRouteOverlay.widthProperty().multiply(translateX / AppConstants.LEVEL_TWO_BOARD_WIDTH));
        smallDeckView.translateYProperty().bind(flightRouteOverlay.heightProperty().multiply(translateY / AppConstants.LEVEL_TWO_BOARD_HEIGHT));

        smallDeckView.minWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(width / AppConstants.LEVEL_TWO_BOARD_WIDTH));
        smallDeckView.maxWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(width / AppConstants.LEVEL_TWO_BOARD_WIDTH));

        smallDeckView.minHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(height / AppConstants.LEVEL_TWO_BOARD_HEIGHT));
        smallDeckView.maxHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(height / AppConstants.LEVEL_TWO_BOARD_HEIGHT));

        Rotate rotate = new Rotate();
        rotate.setAngle(rotation);
        rotate.setPivotX(0);
        rotate.setPivotY(0);
        smallDeckView.getTransforms().add(rotate);

        smallDeckView.setOnMouseClicked((e) -> {
            onClickCallback.accept(model, ordinal, smallDeckView);
        });

        switch (ordinal) {
            case 1:
                firstDeckView = smallDeckView;
                break;
            case 2:
                secondDeckView = smallDeckView;
                break;
            case 3:
                thirdDeckView = smallDeckView;
                break;
            case 4:
                fourthDeckView = smallDeckView;
        }

        flightRouteOverlay.getChildren().add(smallDeckView);
    }

    private void hideSmallDeck(SmallDeckView smallDeckView) {
        if (activeTransitions.containsKey(smallDeckView)) {
            activeTransitions.get(smallDeckView).stop();
        }
        FadeTransition fadeTransition = new FadeTransition(new Duration(1000), smallDeckView);
        fadeTransition.setFromValue(smallDeckView.getOpacity());
        fadeTransition.setToValue(0);
        smallDeckView.setMouseTransparent(true);

        fadeTransition.setOnFinished(event -> {
            smallDeckView.setVisible(false);
            smallDeckView.setPickOnBounds(false);
            activeTransitions.remove(smallDeckView);
        });

        activeTransitions.put(smallDeckView, fadeTransition);
        fadeTransition.play();

    }

    private void showSmallDeck(SmallDeckView smallDeckView) {
        if (activeTransitions.containsKey(smallDeckView)) {
            activeTransitions.get(smallDeckView).stop();
        }
        FadeTransition fadeTransition = new FadeTransition(new Duration(1000), smallDeckView);
        smallDeckView.setOpacity(0);
        fadeTransition.setFromValue(0);
        smallDeckView.setVisible(true);
        fadeTransition.setToValue(1);

        fadeTransition.setOnFinished(event -> {
            smallDeckView.setPickOnBounds(true);
            smallDeckView.setMouseTransparent(false);
            activeTransitions.remove(smallDeckView);
        });

        activeTransitions.put(smallDeckView, fadeTransition);
        fadeTransition.play();
    }

    private void createPlayerInfo() {
        playerInfoBox = new PlayerInfoBox();

        playerInfoBox.setPickOnBounds(false);
        playerInfoBox.minWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(0.23));
        playerInfoBox.maxWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(0.23));
        playerInfoBox.minHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(0.10));
        playerInfoBox.maxHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(0.10));
        playerInfoBox.setPadding(new Insets(20, 20, 20, 20));


        //playerInfoBox.setStyle("-fx-border-color: red; -fx-border-width: 2;");
        StackPane.setAlignment(playerInfoBox, Pos.TOP_LEFT);

        masterPane.getChildren().add(playerInfoBox);
    }


    private void createExitButton() {
        redSquaredExitButton = new RedSquaredExitButton();

        redSquaredExitButton.translateXProperty().bind(masterPane.widthProperty().multiply(0.95).subtract(redSquaredExitButton.widthProperty().divide(2)));
        redSquaredExitButton.translateYProperty().bind(masterPane.heightProperty().multiply(0.02).add(redSquaredExitButton.heightProperty().divide(2)));


        redSquaredExitButton.minWidthProperty().bind(masterPane.widthProperty().multiply(0.075));
        redSquaredExitButton.maxWidthProperty().bind(masterPane.widthProperty().multiply(0.075));
        redSquaredExitButton.minHeightProperty().bind(masterPane.heightProperty().multiply(0.075));
        redSquaredExitButton.maxHeightProperty().bind(masterPane.heightProperty().multiply(0.075));
        StackPane.setAlignment(redSquaredExitButton, Pos.TOP_LEFT);
        redSquaredExitButton.setOnClickCallback((e) -> {
            Request request = new Request();
            CommandGenerator.getInstance().disconnectCommand(request);
            StageManager.getInstance().resetLoginStage();
            StageManager.getInstance().showStage(StageNames.LOGIN_STAGE, Direction.RIGHT);
            dispose();
            GUIClientController.getInstance().reset();

        });
        masterPane.getChildren().add(redSquaredExitButton);
    }

    private void createStartButton() {
        startButton = new StartButton();
        if (GameViewModel.getInstance().isTrialProperty().get()) {
            startButton.translateXProperty().bind(flightRouteOverlay.widthProperty().multiply(313.0 / AppConstants.TRIAL_BOARD_WIDTH));
            startButton.translateYProperty().bind(flightRouteOverlay.heightProperty().multiply(160.0 / AppConstants.TRIAL_BOARD_HEIGHT));
            startButton.minWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(338.0 / AppConstants.TRIAL_BOARD_WIDTH));
            startButton.maxWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(338.0 / AppConstants.TRIAL_BOARD_WIDTH));
        } else {
            startButton.translateXProperty().bind(flightRouteOverlay.widthProperty().multiply(342.0 / AppConstants.LEVEL_TWO_BOARD_WIDTH));
            startButton.translateYProperty().bind(flightRouteOverlay.heightProperty().multiply(190.0 / AppConstants.LEVEL_TWO_BOARD_HEIGHT));
            startButton.minWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(352.0 / AppConstants.LEVEL_TWO_BOARD_WIDTH));
            startButton.maxWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(352.0 / AppConstants.LEVEL_TWO_BOARD_WIDTH));
        }
        StackPane.setAlignment(startButton, Pos.TOP_LEFT);
        toBeRemovedStartButtonCallback = (obs, oldVal, newVal) -> {
            if (newVal) {
                TranslateTransition translateTransition = getTranslateTransition();
                ScaleTransition scaleTransition = startButton.getScaleTransition();
                if (scaleTransition != null && scaleTransition.getStatus() == Animation.Status.RUNNING)
                    scaleTransition.stop();
                startButton.translateXProperty().unbind();
                translateTransition.play();
            }
        };
        startButton.toBeRemovedProperty().addListener(toBeRemovedStartButtonCallback);
        flightRouteOverlay.getChildren().add(startButton);
    }

    private TranslateTransition getTranslateTransition() {
        TranslateTransition translateTransition = new TranslateTransition(new Duration(500), startButton);
        translateTransition.setFromX(startButton.getTranslateX());
        translateTransition.setToX(StageManager.getInstance().getSceneWidth());
        translateTransition.setOnFinished(event -> {
            flightRouteOverlay.getChildren().remove(startButton);
            startButton.toBeRemovedProperty().removeListener(toBeRemovedStartButtonCallback);
        });
        return translateTransition;
    }

    private void createTimerPositionPanes() {
        if (!GameViewModel.getInstance().isTrialProperty().get()) {
            timerPositionPanes = new TimerPositionPanes();
            timerPositionPanes.setPickOnBounds(false);
            timerPositionPanes.minWidthProperty().bind(flightRouteOverlay.widthProperty());
            timerPositionPanes.maxWidthProperty().bind(flightRouteOverlay.widthProperty());
            timerPositionPanes.minHeightProperty().bind(flightRouteOverlay.heightProperty());
            timerPositionPanes.maxHeightProperty().bind(flightRouteOverlay.heightProperty());
            StackPane.setAlignment(timerPositionPanes, Pos.TOP_LEFT);
            timerPositionPanes.setStyle("-fx-border-width: 2; -fx-border-color: red;");
            logger.debug("Timer position panes created");
            flightRouteOverlay.getChildren().add(timerPositionPanes);
        }
    }

    private void createGameLogPane() {
        gameLogPane = new GameLogPane();

        gameLogPane.translateYProperty().bind(masterPane.widthProperty().multiply(0.1));
        gameLogPane.minWidthProperty().bind(masterPane.widthProperty().multiply(0.3));
        gameLogPane.maxWidthProperty().bind(masterPane.widthProperty().multiply(0.3));
        gameLogPane.minHeightProperty().bind(masterPane.heightProperty().multiply(0.80));
        gameLogPane.maxHeightProperty().bind(masterPane.heightProperty().multiply(0.80));
        StackPane.setAlignment(gameLogPane, Pos.TOP_LEFT);
        masterPane.getChildren().add(gameLogPane);
    }

    @Override
    public void dispose() {
        flightRoutePane.dispose();
        gameDeckPane.dispose();
        playerInfoBox.dispose();
        startingRocketHBox.dispose();
        if (timerPositionPanes != null) timerPositionPanes.dispose();
        gameLogPane.dispose();
        DiceViewModel.getInstance().updatedProperty().removeListener(diceUpdated);

    }

    public StageNames getStageName() {
        return StageNames.FLIGHT_BOARD_STAGE;
    }

    public void activateRocketPositionSelection() {
        flightRoutePane.activateRocketPositionSelection();
    }

    public void resetRocketPositionSelection() {
        flightRoutePane.resetRocketPositionSelection();
    }

    public void hideSmallDecks(){
        if(!GameViewModel.getInstance().isTrialProperty().get()) {
            firstDeckView.setVisible(false);
            secondDeckView.setVisible(false);
            thirdDeckView.setVisible(false);
            fourthDeckView.setVisible(false);

            firstDeckView.setMouseTransparent(true);
            secondDeckView.setMouseTransparent(true);
            thirdDeckView.setMouseTransparent(true);
            fourthDeckView.setMouseTransparent(true);
        }
    }

    public void triggerTimer(){
        if(timerCounter!=null) {
            startTimer();
        }
        else createAndStartTimer();
    }

    public void createAndStartTimer(){
        timerCounter = new TimerCounter();
        timerCounter.minWidthProperty().bind(flightRouteOverlay.widthProperty().divide(10));
        timerCounter.maxWidthProperty().bind(flightRouteOverlay.widthProperty().divide(10));
        timerCounter.minHeightProperty().bind(flightRouteOverlay.heightProperty().divide(10));
        timerCounter.maxHeightProperty().bind(flightRouteOverlay.heightProperty().divide(10));
        flightRouteOverlay.getChildren().add(timerCounter);
        timerCounter.start();
        System.out.println("Timer started");
    }

    private void startTimer(){
        timerCounter.stop();
        timerCounter.reset();
        timerCounter.start();
    }
}
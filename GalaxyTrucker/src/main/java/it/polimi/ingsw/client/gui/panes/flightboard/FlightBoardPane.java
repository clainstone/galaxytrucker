package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.DynamicPane;
import it.polimi.ingsw.client.gui.panes.card.CardView;
import it.polimi.ingsw.client.gui.panes.deck.SmallDeckView;
import it.polimi.ingsw.client.gui.panes.info.GameInfoPane;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightBoardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightRouteViewModel;
import it.polimi.ingsw.client.gui.viewmodel.deck.SmallDeckViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.model.Card.Direction;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class FlightBoardPane extends StackPane implements DynamicPane {

    private static final double LAYER_SCALING_PERCENTAGE = 0.7;

    private final StackPane flightRoutePane = new StackPane();
    private final GameInfoPane gameInfoPane = new GameInfoPane();
    private final Pane flightRouteOverlay = new Pane();
    private Image flightRouteImage;
    private ImageView flightRouteImageView;
    ChangeListener<StatusCode> peekPileStatusCodeListener;
    ChangeListener<Boolean> smallDeckDialogCloseListener;

    private final Map<Node, Animation> activeTransitions = new ConcurrentHashMap<>();

    public FlightBoardPane() {
        //this.setMinSize(1270, 720);
        //this.setPrefSize(1270, 720);
        //this.setMaxSize(1920, 1080);

        this.minWidthProperty().bind(StageManager.getInstance().sceneWidthProperty());
        this.maxWidthProperty().bind(StageManager.getInstance().sceneWidthProperty());
        this.minHeightProperty().bind(StageManager.getInstance().sceneHeightProperty());
        this.maxHeightProperty().bind(StageManager.getInstance().sceneHeightProperty());


        setupWallpaper();
        setUpFlightRouteImage();
        setUpFlightRouteOverlay();
        setUpStartingRocketPanes();
        createFlightRoute();
        createGameDeck();
        createSmallDecks();
        createPlayerInfo();

        this.getChildren().add(flightRoutePane);

        //TODO
        //this.getChildren().add(gameInfoPane);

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
        flightRouteImageView.setStyle("-fx-border-color: red; -fx-border-width: 8;");
        flightRoutePane.getChildren().add(flightRouteImageView);
    }

    private void setUpFlightRouteOverlay() {
        flightRouteOverlay.maxWidthProperty().bind(this.widthProperty().multiply(LAYER_SCALING_PERCENTAGE));
        flightRouteOverlay.maxHeightProperty().bind(this.heightProperty().multiply(LAYER_SCALING_PERCENTAGE));
        flightRouteOverlay.minWidthProperty().bind(this.widthProperty().multiply(LAYER_SCALING_PERCENTAGE));
        flightRouteOverlay.minHeightProperty().bind(this.heightProperty().multiply(LAYER_SCALING_PERCENTAGE));
        flightRouteOverlay.setStyle("-fx-border-color: rgba(0, 0, 0, 0.5); -fx-border-width: 5");
        flightRoutePane.getChildren().add(flightRouteOverlay);
    }

    private void setUpStartingRocketPanes() {
        StackPane stackPane = new StackPane();
        StartingRocketBox startingRocketHBox = new StartingRocketBox();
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
        FlightRoutePane flightRoutePane = new FlightRoutePane();
        flightRoutePane.setPickOnBounds(false);
        flightRoutePane.maxWidthProperty().bind(flightRouteOverlay.widthProperty());
        flightRoutePane.maxHeightProperty().bind(flightRouteOverlay.heightProperty());
        flightRoutePane.minWidthProperty().bind(flightRouteOverlay.widthProperty());
        flightRoutePane.minHeightProperty().bind(flightRouteOverlay.heightProperty());
        StackPane.setAlignment(flightRoutePane, Pos.CENTER);
        flightRouteOverlay.getChildren().add(flightRoutePane);
    }

    private void createGameDeck() {
        GameDeckPane gameDeckPane = new GameDeckPane();
        gameDeckPane.setPickOnBounds(false);
        if (GameViewModel.getInstance().isTrialProperty().get()) {
            gameDeckPane.translateXProperty().bind(flightRouteOverlay.widthProperty().multiply(487.0/AppConstants.TRIAL_BOARD_WIDTH));
            gameDeckPane.translateYProperty().bind(flightRouteOverlay.heightProperty().multiply(195.0/AppConstants.TRIAL_BOARD_HEIGHT));
            gameDeckPane.maxWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(250.0/AppConstants.TRIAL_BOARD_WIDTH));
            gameDeckPane.maxHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(200.0/AppConstants.TRIAL_BOARD_HEIGHT));
            gameDeckPane.minWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(250.0/AppConstants.TRIAL_BOARD_WIDTH));
            gameDeckPane.minHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(200.0/AppConstants.TRIAL_BOARD_HEIGHT));
            StackPane.setAlignment(gameDeckPane, Pos.CENTER);
        }
        else{
            gameDeckPane.translateXProperty().bind(flightRouteOverlay.widthProperty().multiply(543.0/AppConstants.LEVEL_TWO_BOARD_WIDTH));
            gameDeckPane.translateYProperty().bind(flightRouteOverlay.heightProperty().multiply(234.0/AppConstants.LEVEL_TWO_BOARD_HEIGHT));
            gameDeckPane.maxWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(250.0/AppConstants.LEVEL_TWO_BOARD_WIDTH));
            gameDeckPane.maxHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(200.0/AppConstants.LEVEL_TWO_BOARD_HEIGHT));
            gameDeckPane.minWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(250.0/AppConstants.LEVEL_TWO_BOARD_WIDTH));
            gameDeckPane.minHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(200.0/AppConstants.LEVEL_TWO_BOARD_HEIGHT));
            StackPane.setAlignment(gameDeckPane, Pos.CENTER);
        }
        gameDeckPane.setSpacing(40);
        gameDeckPane.setVisible(true);

        //TODO remove this
        gameDeckPane.setStyle("-fx-border-color: red; -fx-border-width: 2;");
        flightRouteOverlay.getChildren().add(gameDeckPane);
    }


    private void createSmallDecks(){
        if(!GameViewModel.getInstance().isTrialProperty().get()){

            TriConsumer<SmallDeckViewModel, Integer, SmallDeckView> onClickCallback = (smallDeckViewModel, ordinal, smallDeckView ) -> {
                Request request = new Request();
                peekPileStatusCodeListener = (obs, oldVal, newVal) -> {
                    if(newVal==StatusCode.OK){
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
                    else showError("Busy deck");
                };
                request.getStatusCodeProperty().addListener(peekPileStatusCodeListener);
                CommandGenerator.getInstance().peekPileCommand(request, Integer.toString(ordinal));
            };

            TriConsumer<SmallDeckViewModel, Integer, SmallDeckView> forbiddenClickCallback = (smallDeckViewModel, ordinal, smallDeckView ) -> {
                showError("You can't peek this deck");
            };



            //First small deck
            createSmallDeck(179.0, 517.0, 250.0*0.45, 200.0, 30, FlightBoardViewModel.getInstance().firstObservableDeckProperty().get(), onClickCallback, 1);

            //Second small deck
            createSmallDeck(760.0, 573, 250*0.45,200, -35, FlightBoardViewModel.getInstance().secondObservableDeckProperty().get(), onClickCallback, 2);

            //Third small deck
            createSmallDeck(473,612, 250*0.45,200, 0, FlightBoardViewModel.getInstance().thirdObservableDeckProperty().get(), onClickCallback, 3);

            //Fourth small deck
            createSmallDeck( 580,30,250*0.45,200,180, FlightBoardViewModel.getInstance().thirdObservableDeckProperty().get(), forbiddenClickCallback, 4);

        }
    }

    private void createSmallDeck(double translateX, double translateY, double width, double height,int rotation, SmallDeckViewModel model, TriConsumer<SmallDeckViewModel, Integer, SmallDeckView> onClickCallback, int ordinal){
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

        smallDeckView.setOnMouseClicked((e)->{
            onClickCallback.accept(model, ordinal, smallDeckView);
        });

        flightRouteOverlay.getChildren().add(smallDeckView);
    }

    private void hideSmallDeck(SmallDeckView smallDeckView){
        Platform.runLater(() -> {
            if(activeTransitions.containsKey(smallDeckView)){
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

        });

    }

    private void showSmallDeck(SmallDeckView smallDeckView){
        Platform.runLater(() -> {
            if(activeTransitions.containsKey(smallDeckView)){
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


        });
    }

    private void createPlayerInfo(){
        PlayerInfoBox playerInfoBox = new PlayerInfoBox();

        playerInfoBox.setPickOnBounds(false);
        playerInfoBox.minWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(0.23));
        playerInfoBox.maxWidthProperty().bind(flightRouteOverlay.widthProperty().multiply(0.23));
        playerInfoBox.minHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(0.10));
        playerInfoBox.maxHeightProperty().bind(flightRouteOverlay.heightProperty().multiply(0.10));
        playerInfoBox.setPadding(new Insets(20, 20, 20, 20));


        playerInfoBox.setStyle("-fx-border-color: red; -fx-border-width: 2;");
        StackPane.setAlignment(playerInfoBox, Pos.TOP_LEFT);

        flightRoutePane.getChildren().add(playerInfoBox);
    }



    @Override
    public void showError(String text) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(text);
            alert.showAndWait();
        });
    }

    @Override
    public void showInfo(String text) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Information");
            alert.setHeaderText(null);
            alert.setContentText(text);
            alert.show();
        });
    }

    @Override
    public void showConfirmationDialog(Consumer<Boolean> callback, String title, String... choices) {

    }

    @Override
    public TranslateTransition translate(Direction direction, boolean wasCurrentPane) {
        return StageManager.getInstance().translateTransition(this, direction, wasCurrentPane);
    }
}
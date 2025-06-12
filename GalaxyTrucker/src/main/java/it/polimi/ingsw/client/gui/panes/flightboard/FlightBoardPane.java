package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.DynamicPane;
import it.polimi.ingsw.client.gui.panes.info.GameInfoPane;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightRouteViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.model.Card.Direction;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import java.util.function.Consumer;

public class FlightBoardPane extends StackPane implements DynamicPane {

    private static final double LAYER_SCALING_PERCENTAGE = 0.7;

    private final StackPane flightRoutePane = new StackPane();
    private final GameInfoPane gameInfoPane = new GameInfoPane();
    private final Pane flightRouteOverlay = new Pane();
    private Image flightRouteImage;
    private ImageView flightRouteImageView;

    public FlightBoardPane() {
        this.setMinSize(1270, 720);
        this.setPrefSize(1270, 720);
        this.setMaxSize(1920, 1080);
        setupWallpaper();
        setUpFlightRouteImage();
        setUpFlightRouteOverlay();
        setUpStartingRocketPanes();
        createFlightRoute();
        createGameDeck();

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
        gameDeckPane.setVisible(false);
        gameDeckPane.setSpacing(40);
        gameDeckPane.setVisible(true);

        //TODO remove this
        gameDeckPane.setStyle("-fx-border-color: red; -fx-border-width: 2;");
        flightRouteOverlay.getChildren().add(gameDeckPane);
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
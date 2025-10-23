package it.polimi.ingsw.client.gui.panes.ship;

import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.GUIClientController;
import it.polimi.ingsw.client.gui.dataformat.MyDataFormats;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.stagemanager.StageNames;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.layout.StackPane;

import java.net.URL;

/**
 * Represents the graphical interface of a ship in the game, providing different components like
 * grid overlays, player hand, button pane, and additional information panes.
 */
public class ShipPane extends StackPane {

    private final URL TRIAL_SHIP_IMAGE_PATH = getClass().getResource("/graphic/cardboard/cardboard-1.jpg");
    private final URL LEVEL_TWO_SHIP_IMAGE_PATH = getClass().getResource("/graphic/cardboard/cardboard-1b.jpg");
    private final double LAYER_SCALING_PERCENTAGE = 0.7;
    private final double MARGIN_V = 32.0;
    private final double MARGIN_H = 37.0;
    private Image shipImage;
    private ImageView shipImageView;
    private StackPane shipGridOverlay = new StackPane();
    private ShipGridPane shipGridPane;
    private HandPane handPane;
    private ButtonPane buttonPane;
    private BottomShipPane bottomPane;
    private GameInfoPane gameInfoPane;
    private String nickname;


/*================================CONSTRUCTORS AREA==================================*/
    public ShipPane(String nickname) {
        this.nickname = nickname;
        this.minWidthProperty().bind(StageManager.getInstance().sceneWidthProperty());
        this.maxWidthProperty().bind(StageManager.getInstance().sceneWidthProperty());
        this.minHeightProperty().bind(StageManager.getInstance().sceneHeightProperty());
        this.maxHeightProperty().bind(StageManager.getInstance().sceneHeightProperty());
        setUpShipImage();
        setUpShipGridOverlay();
        setUpShipGrid();
        setUpButtonPane();
        setUpClickToBeBlocked();
        setUpBuildingClick();
        setUpCrewMembersPane();
        setUpPlayerHand();
        setUpInfoPane();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void removeShipClickActions() {
        shipGridPane.removeShipClickActions();
        handPane.removeShipClickActions();
        this.setOnMouseClicked(null);
        shipGridOverlay.setOnMouseClicked(null);
    }

    public void activateDeleteClickActions() {
        shipGridPane.activateShipDeleteActions();
    }

    public void hideShipButtons() {
        buttonPane.removeAllButtons();
    }

    public void showCrewBottomBar() {
        bottomPane.showCrewBottomBar();
    }

    public void showButton(ButtonType buttonType) {
        switch (buttonType) {
            case STOP -> buttonPane.addStopButton();
            case CHECK_SHIP -> buttonPane.addCheckShipButton();
            case CALCULATE -> buttonPane.addCalculateButton();
            case SHOW_DICE -> buttonPane.addShowDicesButton();
            case ROLL_DICE -> buttonPane.addRollDiceButton();
            case DEBUG -> buttonPane.addDebugButton();
        }
    }

    public void showChoiceButtons() {
        buttonPane.addYesAndNoButtons();
    }

    public void activateShipPopulateActions() {
        shipGridPane.activateShipPopulateActions();
    }

    public void activateMoveGoodsActions() {
        setUpCleanUpClick();
        shipGridPane.activateMoveGoodsActions();
    }

    public void hideBottomBar() {
        bottomPane.hideAndDeleteAll();
    }

    public void showPlanetBottomBar() {
        bottomPane.showPlanetBottomBar();
    }

    public void showGoodsToLoad() {
        bottomPane.showGoodsToLoad();
    }

    public void activateActivateActions() {
        setUpCleanUpClick();
        shipGridPane.activateActivateActions();
    }

    public void activateRemoveGoodsActions() {
        setUpCleanUpClick();
        shipGridPane.activateRemoveGoodsActions();
    }

    public void activateChooseClickActions() {
        setUpCleanUpClick();
        shipGridPane.activateChooseClickActions();
    }

/*================================GETTERS AREA==================================*/
    public StageNames getStageName() {
        return StageNames.MY_SHIP_STAGE;
    }

    private void setUpClickToBeBlocked() {
        shipGridOverlay.setOnMouseClicked(event -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            if (clipboard.hasContent(MyDataFormats.COMPONENT_REMOVE_FROM_HAND)) event.consume();
        });
    }

    private void setUpBuildingClick() {
        this.setOnMouseClicked(event -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            if (clipboard.hasContent(MyDataFormats.COMPONENT_REMOVE_FROM_HAND)) {
                Request request = new Request();
                CommandGenerator.getInstance().removeTileFromHandCommand(request);
                MyDataFormats.clearClipboard();
            }
        });
    }

    private void setUpCleanUpClick() {
        this.setOnMouseClicked(event -> {
            System.out.println("Clean up click");
            MyDataFormats.clearClipboard();
            event.consume();
        });
    }

    private void setupWallpaper() {
        Image wallpaperImage = new Image(AppConstants.BACKGROUND_PATH);
        ImageView wallpaper = new ImageView(wallpaperImage);
        wallpaper.fitWidthProperty().bind(this.widthProperty());
        wallpaper.fitHeightProperty().bind(this.heightProperty());
        this.getChildren().add(wallpaper);
    }

    private void setUpShipImage() {
        if (GameViewModel.getInstance().isTrialProperty().get()) {
            shipImage = new Image(TRIAL_SHIP_IMAGE_PATH.toString());
        } else if (!GameViewModel.getInstance().isTrialProperty().get()) {
            shipImage = new Image(LEVEL_TWO_SHIP_IMAGE_PATH.toString());
        }
        shipImageView = new ImageView(shipImage);
        shipImageView.setPreserveRatio(false);
        shipImageView.setSmooth(true);
        shipImageView.setCache(true);
        shipImageView.setMouseTransparent(true);
        shipImageView.fitWidthProperty().bind(shipGridOverlay.widthProperty());
        shipImageView.fitHeightProperty().bind(shipGridOverlay.heightProperty());
        shipImageView.translateXProperty().bind(shipGridOverlay.translateXProperty());
        shipImageView.translateYProperty().bind(shipGridOverlay.translateYProperty());
        this.getChildren().add(shipImageView);
    }

    private void setUpShipGridOverlay() {

        shipGridOverlay.minWidthProperty().bind(this.widthProperty().multiply(LAYER_SCALING_PERCENTAGE));
        shipGridOverlay.maxWidthProperty().bind(this.widthProperty().multiply(LAYER_SCALING_PERCENTAGE));
        shipGridOverlay.minHeightProperty().bind(this.heightProperty().multiply(LAYER_SCALING_PERCENTAGE));
        shipGridOverlay.maxHeightProperty().bind(this.heightProperty().multiply(LAYER_SCALING_PERCENTAGE));
        this.getChildren().add(shipGridOverlay);
    }

    private void setUpShipGrid() {
        shipGridPane = new ShipGridPane(nickname);

        shipGridPane.minWidthProperty().bind(shipGridOverlay.widthProperty().multiply((AppConstants.LEVEL_TWO_SHIPGRID_WIDTH - (MARGIN_H * 2)) / AppConstants.LEVEL_TWO_SHIPGRID_WIDTH));
        shipGridPane.maxWidthProperty().bind(shipGridOverlay.widthProperty().multiply((AppConstants.LEVEL_TWO_SHIPGRID_WIDTH - (MARGIN_H * 2)) / AppConstants.LEVEL_TWO_SHIPGRID_WIDTH));
        shipGridPane.minHeightProperty().bind(shipGridOverlay.heightProperty().multiply((AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT - (MARGIN_V * 2)) / AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT));
        shipGridPane.maxHeightProperty().bind(shipGridOverlay.heightProperty().multiply((AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT - (MARGIN_V * 2)) / AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT));
        shipGridOverlay.getChildren().add(shipGridPane);
    }

    private void setUpPlayerHand() {
        if (nickname.equals(GUIClientController.getInstance().getNickname())) {
            handPane = new HandPane(nickname);
            handPane.setPickOnBounds(false);
            StackPane.setAlignment(handPane, Pos.TOP_LEFT);

            handPane.minWidthProperty().bind(this.widthProperty().multiply((1 - LAYER_SCALING_PERCENTAGE) / 2));
            handPane.maxWidthProperty().bind(this.widthProperty().multiply((1 - LAYER_SCALING_PERCENTAGE) / 2));

            handPane.minHeightProperty().bind(this.heightProperty().multiply((LAYER_SCALING_PERCENTAGE) / 3));
            handPane.maxHeightProperty().bind(this.heightProperty().multiply((LAYER_SCALING_PERCENTAGE) / 3));

            handPane.translateYProperty().bind(this.heightProperty().multiply(LAYER_SCALING_PERCENTAGE - 0.1));
            handPane.setTranslateX(0);
            this.getChildren().add(handPane);
        }
    }

    private void setUpButtonPane() {
        if (nickname.equals(GUIClientController.getInstance().getNickname())) {
            buttonPane = new ButtonPane();
            StackPane.setAlignment(buttonPane, Pos.TOP_RIGHT);
            buttonPane.minWidthProperty().bind(this.widthProperty().multiply((1 - LAYER_SCALING_PERCENTAGE) / 2));
            buttonPane.maxWidthProperty().bind(this.widthProperty().multiply((1 - LAYER_SCALING_PERCENTAGE) / 2));
            buttonPane.minHeightProperty().bind(this.heightProperty().multiply((LAYER_SCALING_PERCENTAGE) / 3));
            buttonPane.maxHeightProperty().bind(this.heightProperty().multiply((LAYER_SCALING_PERCENTAGE) / 3));
            //buttonPane.translateXProperty().bind(buttonPane.widthProperty().multiply(-1));
            buttonPane.translateYProperty().bind(this.heightProperty().subtract(buttonPane.heightProperty()).divide(2));

            this.getChildren().add(buttonPane);
        }
    }

    private void setUpCrewMembersPane() {
        if (nickname.equals(GUIClientController.getInstance().getNickname())) {
            bottomPane = new BottomShipPane();
            StackPane.setAlignment(bottomPane, Pos.BOTTOM_LEFT);
            bottomPane.minWidthProperty().bind(shipGridOverlay.widthProperty());
            bottomPane.maxWidthProperty().bind(shipGridOverlay.widthProperty());
            bottomPane.minHeightProperty().bind(this.heightProperty().multiply((1 - LAYER_SCALING_PERCENTAGE) / 2));
            bottomPane.maxHeightProperty().bind(this.heightProperty().multiply((1 - LAYER_SCALING_PERCENTAGE) / 2));
            bottomPane.translateXProperty().bind(shipGridOverlay.layoutXProperty());
            this.getChildren().add(bottomPane);
        }
    }

    private void setUpInfoPane() {
        if (nickname.equals(GUIClientController.getInstance().getNickname())) {
            gameInfoPane = new GameInfoPane();
            StackPane.setAlignment(gameInfoPane, Pos.TOP_LEFT);
            gameInfoPane.minWidthProperty().bind(shipGridOverlay.widthProperty());
            gameInfoPane.maxWidthProperty().bind(shipGridOverlay.widthProperty());
            gameInfoPane.minHeightProperty().bind(this.heightProperty().multiply((1 - LAYER_SCALING_PERCENTAGE) / 2));
            gameInfoPane.maxHeightProperty().bind(this.heightProperty().multiply((1 - LAYER_SCALING_PERCENTAGE) / 2));
            gameInfoPane.translateXProperty().bind(shipGridOverlay.layoutXProperty());
            this.getChildren().add(gameInfoPane);
        }
    }


}

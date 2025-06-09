package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.model.Card.CardLevel;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.panes.deck.SmallDeckView;
import it.polimi.ingsw.client.gui.panes.rocket.RocketView;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightBoardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightRouteViewModel;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.deck.SmallDeckViewModel;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.HashMap;

public class FlightRoutePane extends StackPane{

    private final HashMap<Integer, RocketPositionPane> rocketPositionPanes = new HashMap<>();
    private final ImageView imageView;
    private final Pane overlayPane;
    private Image backGroundImage;
    private ImageView backGroundImageView;
    private Pane itemsPane;
    private double scaleFactor;
    private HBox rocketsStart;

    private StackPane boardContainer;

    private SmallDeckView gameDeck;
    private SmallDeckView firstDeck;
    private SmallDeckView secondDeck;
    private SmallDeckView thirdDeck;
    private SmallDeckView fourthDeck;


    public FlightRoutePane(FlightRouteViewModel model) {

        this.setBackground(Background.EMPTY);
        this.setPickOnBounds(false);

        backGroundImage = new Image(AppConstants.BACKGROUND_PATH);
        backGroundImageView = new ImageView(backGroundImage);
        backGroundImageView.setMouseTransparent(true);

        Image image = new Image(FlightRouteViewModel.getInstance().imagePathProperty().get());
        imageView = new ImageView(image);
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(image.getWidth()*1.3);
        imageView.setFitHeight(image.getHeight()*1.3);
        imageView.setMouseTransparent(true);

        overlayPane = new Pane();
        overlayPane.minWidthProperty().bind(imageView.fitWidthProperty());
        overlayPane.maxWidthProperty().bind(imageView.fitWidthProperty());
        overlayPane.minHeightProperty().bind(imageView.fitHeightProperty());
        overlayPane.maxHeightProperty().bind(imageView.fitHeightProperty());
        overlayPane.setPickOnBounds(false);


        // Assicurati che il background si adatti alle dimensioni del contenitore
        backGroundImageView.fitWidthProperty().bind(this.widthProperty());
        backGroundImageView.fitHeightProperty().bind(this.heightProperty());
        backGroundImageView.setPreserveRatio(false); // Per riempire completamente



        this.getChildren().addAll(backGroundImageView, imageView, overlayPane);

    }

    public void onShow(){


        scaleFactor = imageView.getFitWidth()/imageView.getImage().getWidth();

        System.out.println(overlayPane.widthProperty());
        System.out.println(overlayPane.heightProperty());




        createRocketPositionPanes();
        createRocketStartingPositionPane();
        createGameDeck();
        createBuildingDecks();
    }


    private void createRocketPositionPanes() {

        //TODO aggiungere condizione volo di prova

        int size = AppConstants.ROCKET_POSITION_PANE_SIZE;

        rocketPositionPanes.put(0, new RocketPositionPane(0, (725 * scaleFactor) - size / 2, (124 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(1, new RocketPositionPane(1, (800 * scaleFactor) - size / 2, (157 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(2, new RocketPositionPane(2, (866 * scaleFactor) - size / 2, (204 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(3, new RocketPositionPane(3, (915 * scaleFactor) - size / 2, (280 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(4, new RocketPositionPane(4, (909 * scaleFactor) - size / 2, (373 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(5, new RocketPositionPane(5, (854 * scaleFactor) - size / 2, (439 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(6, new RocketPositionPane(6, (786 * scaleFactor) - size / 2, (486 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(7, new RocketPositionPane(7, (711 * scaleFactor) - size / 2, (513 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(8, new RocketPositionPane(8, (630 * scaleFactor) - size / 2, (531 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(9, new RocketPositionPane(9, (554 * scaleFactor) - size / 2, (540 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(10, new RocketPositionPane(10, (473 * scaleFactor) - size / 2, (538 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(11, new RocketPositionPane(11, (396 * scaleFactor) - size / 2, (529 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(12, new RocketPositionPane(12, (317 * scaleFactor) - size / 2, (510 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(13, new RocketPositionPane(13, (242 * scaleFactor) - size / 2, (478 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(14, new RocketPositionPane(14, (174 * scaleFactor) - size / 2, (430 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(15, new RocketPositionPane(15, (126 * scaleFactor) - size / 2, (354 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(16, new RocketPositionPane(16, (134 * scaleFactor) - size / 2, (261 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(17, new RocketPositionPane(17, (188 * scaleFactor) - size / 2, (195 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(18, new RocketPositionPane(18, (255 * scaleFactor) - size / 2, (151 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(19, new RocketPositionPane(19, (333 * scaleFactor) - size / 2, (121 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(20, new RocketPositionPane(20, (411 * scaleFactor) - size / 2, (103 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(21, new RocketPositionPane(21, (486 * scaleFactor) - size / 2, (97 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(22, new RocketPositionPane(22, (567 * scaleFactor) - size / 2, (97 * scaleFactor) - size / 2, size));
        rocketPositionPanes.put(23, new RocketPositionPane(23, (645 * scaleFactor) - size / 2, (108 * scaleFactor) - size / 2, size));
        for (RocketPositionPane rocketPositionPane : rocketPositionPanes.values()) {
            overlayPane.getChildren().add(rocketPositionPane);
        }


    }

    private void createRocketStartingPositionPane() {
        rocketsStart = new HBox();
        rocketsStart.setPadding(new Insets(10, 20, 10, 20));
        rocketsStart.setSpacing(60);
        rocketsStart.setLayoutX(385 * scaleFactor);
        rocketsStart.setLayoutY(16 * scaleFactor);
        rocketsStart.getChildren().add(new RocketView(RocketColor.BLUE));
        rocketsStart.getChildren().add(new RocketView(RocketColor.GREEN));
        rocketsStart.getChildren().add(new RocketView(RocketColor.RED));
        rocketsStart.getChildren().add(new RocketView(RocketColor.YELLOW));
        overlayPane.getChildren().add(rocketsStart);


    }

    private void createGameDeck() {

        ListProperty<CardViewModel> cardList = new SimpleListProperty<>(FXCollections.observableArrayList());
        CardViewModel card1 = FlightBoardViewModel.getInstance().getViewModel("1");
        card1.setBackImagePath(CardLevel.TWO);
        cardList.get().add(card1);
        CardViewModel card2 = FlightBoardViewModel.getInstance().getViewModel("2");
        card2.setBackImagePath(CardLevel.TWO);
        cardList.get().add(card2);
        CardViewModel card3 = FlightBoardViewModel.getInstance().getViewModel("3");
        card3.setBackImagePath(CardLevel.TWO);
        cardList.get().add(card3);

        SmallDeckViewModel model = new SmallDeckViewModel();
        model.setCardsProperty(cardList);
        SmallDeckView smallDeckView = new SmallDeckView(model);
        smallDeckView.setLayoutX(525 * scaleFactor);
        smallDeckView.setLayoutY(220 * scaleFactor);
        overlayPane.getChildren().add(smallDeckView);

        SmallDeckView smallDeckView2 = new SmallDeckView(model);
        smallDeckView2.setLayoutX(680 * scaleFactor);
        smallDeckView2.setLayoutY(220 * scaleFactor);
        overlayPane.getChildren().add(smallDeckView2);
    }

    private void createBuildingDecks() {


        ListProperty<CardViewModel> cardList = new SimpleListProperty<>(FXCollections.observableArrayList());
        CardViewModel card1 = FlightBoardViewModel.getInstance().getViewModel("1");
        card1.setBackImagePath(CardLevel.TWO);
        cardList.get().add(card1);
        CardViewModel card2 = FlightBoardViewModel.getInstance().getViewModel("2");
        card2.setBackImagePath(CardLevel.TWO);
        cardList.get().add(card2);
        CardViewModel card3 = FlightBoardViewModel.getInstance().getViewModel("3");
        card3.setBackImagePath(CardLevel.TWO);
        cardList.get().add(card3);

        SmallDeckViewModel model = new SmallDeckViewModel();
        model.setCardsProperty(cardList);
        SmallDeckView smallDeckView = new SmallDeckView(model);
        smallDeckView.setTranslateX(114);
        smallDeckView.setTranslateY(657);
        smallDeckView.setRotate(35);
        smallDeckView.setPickOnBounds(false);
        overlayPane.getChildren().add(smallDeckView);



    }


}

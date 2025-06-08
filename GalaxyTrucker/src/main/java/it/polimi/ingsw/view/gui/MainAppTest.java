package it.polimi.ingsw.view.gui;

import it.polimi.ingsw.view.gui.panes.flightboard.FlightRoutePane;
import it.polimi.ingsw.view.gui.viewmodel.board.FlightBoardViewModel;
import it.polimi.ingsw.view.gui.viewmodel.board.FlightRouteViewModel;
import it.polimi.ingsw.view.gui.viewmodel.game.GameViewModel;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainAppTest extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        Pane root = new Pane();
        root.setPrefSize(AppConstants.PRIMARY_STAGE_WIDTH, AppConstants.PRIMARY_STAGE_HEIGHT);
        GameViewModel.setIsTrial(false);
        FlightBoardViewModel.start();
        /*
        AlienView firstAlien = new AlienView(AlienColor.PURPLE);
        firstAlien.setLayoutX(150);
        firstAlien.setLayoutY(150);
        root.getChildren().addAll(firstAlien);

        AlienView secondAlien = new AlienView(AlienColor.BROWN);
        secondAlien.setLayoutX(300);
        secondAlien.setLayoutY(150);
        root.getChildren().addAll(secondAlien);

        GoodsView firstGoods = GoodsView.createGoodsView(GoodsColor.BLUE);
        firstGoods.setLayoutX(150);
        firstGoods.setLayoutY(300);
        root.getChildren().addAll(firstGoods);

        GoodsView secondGoods = GoodsView.createGoodsView(GoodsColor.RED);
        secondGoods.setLayoutX(300);
        secondGoods.setLayoutY(600);
        root.getChildren().addAll(secondGoods);


        RocketView rocketView = RocketView.createRocketView(RocketColor.BLUE);
        rocketView.setLayoutX(300);
        rocketView.setLayoutY(300);
        root.getChildren().addAll(rocketView);

        RocketView rocketView1 = RocketView.createRocketView(RocketColor.RED);
        rocketView1.setLayoutX(600);
        rocketView1.setLayoutY(350);
        root.getChildren().addAll(rocketView1);

        RocketView rocketView2 = RocketView.createRocketView(RocketColor.GREEN);
        rocketView2.setLayoutX(300);
        rocketView2.setLayoutY(400);
        root.getChildren().addAll(rocketView2);

        RocketView rocketView3 = RocketView.createRocketView(RocketColor.YELLOW);
        rocketView3.setLayoutX(300);
        rocketView3.setLayoutY(450);
        root.getChildren().addAll(rocketView3);


        BatteryView batteryView = new BatteryView();
        batteryView.setLayoutX(300);
        batteryView.setLayoutY(500);
        root.getChildren().addAll(batteryView);

        FlightBoardViewModel.start();
        CardViewModel viewModel = FlightBoardViewModel.getViewModel("22");
        viewModel.setBackImagePath(CardLevel.TWO);
        CardView cardView = new CardView(viewModel);
        cardView.setLayoutX(200);
        cardView.setLayoutY(300);
        root.getChildren().addAll(cardView);

        ListProperty<CardViewModel> cardList = new SimpleListProperty<>(FXCollections.observableArrayList());
        CardViewModel card1 = FlightBoardViewModel.getViewModel("1");
        card1.setBackImagePath(CardLevel.TWO);
        cardList.get().add(card1);
        CardViewModel card2 = FlightBoardViewModel.getViewModel("2");
        card2.setBackImagePath(CardLevel.TWO);
        cardList.get().add(card2);
        CardViewModel card3 = FlightBoardViewModel.getViewModel("3");
        card3.setBackImagePath(CardLevel.TWO);
        cardList.get().add(card3);

        SmallDeckViewModel model = new SmallDeckViewModel();
        model.setCardsProperty(cardList);
        SmallDeckView smallDeckView = new SmallDeckView(model);
        smallDeckView.setLayoutX(600);
        smallDeckView.setLayoutY(300);
        root.getChildren().addAll(smallDeckView);

         */
        FlightRouteViewModel.setImagePath();
        FlightRoutePane flightRouteView = new FlightRoutePane(null);


        root.getChildren().addAll(flightRouteView);

        Scene scene = new Scene(root);

        primaryStage.setOnShown(event -> {
            flightRouteView.layoutXProperty().bind(
                    root.widthProperty()
                            .subtract(flightRouteView.widthProperty())
                            .divide(2)
            );
            flightRouteView.layoutYProperty().bind(
                    root.heightProperty()
                            .subtract(flightRouteView.heightProperty())
                            .divide(2)
            );
            System.out.println("Centering bindings applied on stage shown.");
            System.out.println("Root size: " + root.getWidth() + "x" + root.getHeight());
            System.out.println("FlightRouteView pref size: " + flightRouteView.getPrefWidth() + "x" + flightRouteView.getPrefHeight());
        });

        flightRouteView.prefWidthProperty().bind(root.widthProperty());
        flightRouteView.prefHeightProperty().bind(root.heightProperty());

        primaryStage.setTitle("Galaxy Trucker");
        primaryStage.setMinWidth(AppConstants.PRIMARY_STAGE_WIDTH);
        primaryStage.setMinHeight(AppConstants.PRIMARY_STAGE_HEIGHT);

        scene.setOnDragOver(event -> event.acceptTransferModes(javafx.scene.input.TransferMode.COPY));

        primaryStage.setScene(scene);
        primaryStage.show();
    }
}

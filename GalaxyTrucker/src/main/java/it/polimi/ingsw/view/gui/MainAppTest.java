package it.polimi.ingsw.view.gui;

import it.polimi.ingsw.model.Card.CardLevel;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.view.gui.panes.battery.BatteryView;
import it.polimi.ingsw.view.gui.panes.card.CardView;
import it.polimi.ingsw.view.gui.panes.crew.AlienView;
import it.polimi.ingsw.view.gui.panes.goods.GoodsView;
import it.polimi.ingsw.view.gui.panes.rocket.RocketView;
import it.polimi.ingsw.view.gui.viewmodel.board.FlightBoardViewModel;
import it.polimi.ingsw.view.gui.viewmodel.card.CardViewModel;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class MainAppTest extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        Pane root = new Pane();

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

        Scene scene = new Scene(root);

        primaryStage.setTitle("Galaxy Trucker");
        primaryStage.setWidth(1000);
        primaryStage.setHeight(1000);

        scene.setOnDragOver(event -> event.acceptTransferModes(javafx.scene.input.TransferMode.COPY));

        primaryStage.setScene(scene);
        primaryStage.show();
    }
}

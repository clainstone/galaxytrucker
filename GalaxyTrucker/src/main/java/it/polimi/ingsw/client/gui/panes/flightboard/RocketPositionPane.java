package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.client.gui.viewmodel.rocket.RocketViewModel;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.panes.rocket.RocketView;
import javafx.geometry.Pos;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.HashMap;

public class RocketPositionPane extends Pane{

    private int positionNumber;

    private final HashMap<RocketColor, RocketView> rocketViews = new HashMap<>();

    private final Pane transparentPane = new Pane();

    public RocketPositionPane(int ordinal, double x, double y, double size) {

        positionNumber=ordinal;

        rocketViews.put(RocketColor.RED, new RocketView(new RocketViewModel(RocketColor.RED)));
        rocketViews.put(RocketColor.BLUE, new RocketView(new RocketViewModel(RocketColor.BLUE)));
        rocketViews.put(RocketColor.YELLOW, new RocketView(new RocketViewModel(RocketColor.YELLOW)));
        rocketViews.put(RocketColor.GREEN, new RocketView(new RocketViewModel(RocketColor.GREEN)));
        transparentPane.setStyle("-fx-background-color: transparent;");

        this.setPrefSize(size, size);
        transparentPane.setPrefSize(AppConstants.ROCKET_POSITION_PANE_SIZE, AppConstants.ROCKET_POSITION_PANE_SIZE);

        this.setLayoutX(x);
        this.setLayoutY(y);

        this.getChildren().add(transparentPane);


        Rectangle debugRect = new Rectangle(20, 20);
        debugRect.setFill(Color.TRANSPARENT);
        debugRect.setStroke(Color.RED); // Bordo rosso per vedere lo stallo
        debugRect.setStrokeWidth(1);
        this.getChildren().add(debugRect);




        this.setOnMouseClicked((e) -> {
            showRocket(RocketColor.BLUE);
        });

    }

    public void showRocket(RocketColor rocketColor){
        RocketView rocketView = rocketViews.get(rocketColor);
        StackPane.setAlignment(rocketView, Pos.CENTER);
        this.getChildren().clear();
        this.getChildren().add(rocketView);
    }

    public void setTransparentPane(){
        this.getChildren().removeFirst();
        this.getChildren().add(transparentPane);
    }

    public int getPositionNumber(){
        return positionNumber;
    }
}

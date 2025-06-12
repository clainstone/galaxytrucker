package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;

import java.util.HashMap;

public class FlightRoutePane extends AnchorPane {

    private HashMap<Integer, RocketPositionPane> rocketPositionPaneHashMap;

    public FlightRoutePane(){
        rocketPositionPaneHashMap = new HashMap<>();
        if(GameViewModel.getInstance().isTrialProperty().get()){
            for(RocketPositionPanePosition position : PositionsLoader.getInstance().getPositionsTrial().values()){
                createPositionPane(position);
            }
        }
        else{
            for(RocketPositionPanePosition position : PositionsLoader.getInstance().getPositionsLevelTwo().values()){
                createPositionPane(position);
            }
        }
        this.setStyle("-fx-border-color: red;fx-border-width: 8px;fx-border-style: solid;");
    }

    private void createPositionPane(RocketPositionPanePosition positionPanePosition){
        RocketPositionPane rocketPositionPane = new RocketPositionPane(positionPanePosition.getOrdinal());
        rocketPositionPane.translateXProperty().bind(this.widthProperty().multiply(positionPanePosition.getValue_x()).subtract(rocketPositionPane.widthProperty().divide(2)));
        rocketPositionPane.translateYProperty().bind(this.heightProperty().multiply(positionPanePosition.getValue_y()).subtract(rocketPositionPane.heightProperty().divide(2)));
        rocketPositionPaneHashMap.put(positionPanePosition.getOrdinal(), rocketPositionPane);
        if(GameViewModel.getInstance().isTrialProperty().get()) {
            rocketPositionPane.minWidthProperty().bind(this.widthProperty().multiply(39.0 / 985));
            rocketPositionPane.minHeightProperty().bind(this.heightProperty().multiply(39.0 / 546));
            rocketPositionPane.maxWidthProperty().bind(this.widthProperty().multiply(39.0 / 985));
            rocketPositionPane.maxHeightProperty().bind(this.heightProperty().multiply(39.0 / 546));
        }
        else{
            rocketPositionPane.minWidthProperty().bind(this.widthProperty().multiply(39.0 / 1055));
            rocketPositionPane.minHeightProperty().bind(this.heightProperty().multiply(39.0 / 639));
            rocketPositionPane.maxWidthProperty().bind(this.widthProperty().multiply(39.0 / 1055));
            rocketPositionPane.maxHeightProperty().bind(this.heightProperty().multiply(39.0 / 639));
        }

        rocketPositionPane.setStyle("-fx-border-color: red;fx-border-width: 8px;fx-border-style: solid;");
        this.getChildren().add(rocketPositionPane);
    }
}

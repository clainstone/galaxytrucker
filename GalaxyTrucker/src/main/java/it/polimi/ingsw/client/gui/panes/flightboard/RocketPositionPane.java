package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.client.gui.viewmodel.rocket.RocketViewModel;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.client.gui.panes.rocket.RocketView;
import javafx.application.Platform;
import javafx.scene.layout.Pane;

public class RocketPositionPane extends Pane{
    private int ordinal;
    private RocketView rocketView;



    public RocketPositionPane(int ordinal) {
        this.ordinal =ordinal;
    }


    public int getOrdinal(){
        return ordinal;
    }

    public void addRocketView(RocketView rocketView){
        //TODO aggiungere animazione
        Platform.runLater(()->{
            getChildren().add(rocketView);
        });
    }

    public RocketView removeRocket(){
        //TODO aggiungere animazione
        Platform.runLater(()->{
            getChildren().remove(rocketView);
        });
        return rocketView;
    }

    private void animateAddition(RocketView rocketView){

    }

    private void animateRemoval(RocketView rocketView){

    }


}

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
    private RocketView rocketView;



    public RocketPositionPane(int ordinal) {
        positionNumber=ordinal;
    }
    public int getPositionNumber(){
        return positionNumber;
    }
}

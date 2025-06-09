package it.polimi.ingsw.client.gui.viewmodel.rocket;

import it.polimi.ingsw.model.Player.RocketColor;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class RocketViewModel {

    private final String prefix = "graphic/rockets";

    private final String redRocket = prefix+"/red.png";
    private final String blueRocket = prefix+"/blue.png";
    private final String yellowRocket = prefix+"/yellow.png";
    private final String greenRocket = prefix+"/green.png";

    private final StringProperty imagePath = new SimpleStringProperty();

    public RocketViewModel(RocketColor rocketColor){
        switch (rocketColor){
            case RED -> {
                imagePath.set(redRocket);
            }
            case BLUE -> {
                imagePath.set(blueRocket);
            }
            case GREEN -> {
                imagePath.set(greenRocket);
            }
            case YELLOW -> {
                imagePath.set(yellowRocket);
            }
        }
    }


    public StringProperty imagePathProperty(){
        return imagePath;
    }

    public static RocketViewModel createRocket(RocketColor rocketColor){
        return new RocketViewModel(rocketColor);
    }



}

package it.polimi.ingsw.client.gui.viewmodel.battery;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class BatteryViewModel {
    private final String prefix = "/graphic/battery";
    private final String path = getClass().getResource(prefix+"/battery.png").toString();
    private final StringProperty imagePath = new SimpleStringProperty(path);

    public BatteryViewModel(){

    }

    public StringProperty imagePathProperty(){
        return imagePath;
    }
}


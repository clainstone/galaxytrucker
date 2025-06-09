package it.polimi.ingsw.client.gui.viewmodel.crew;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class HumanViewModel {

    private final String prefix = "graphic/crewmembers  ";

    private final StringProperty imagePath = new SimpleStringProperty(prefix+"/human.png");

    public HumanViewModel(){

    }

    public StringProperty imagePathProperty(){
        return imagePath;
    }

}

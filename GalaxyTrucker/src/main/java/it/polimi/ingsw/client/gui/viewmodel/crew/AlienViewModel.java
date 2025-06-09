package it.polimi.ingsw.client.gui.viewmodel.crew;

import it.polimi.ingsw.model.Crew.AlienColor;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class AlienViewModel {

    private final String prefix = "graphic/crewmembers";

    private final String purple_alien_path = prefix+"/purple_alien.png";
    private final String brown_alien_path = prefix+"/brown_alien.png";

    private final StringProperty imagePath = new SimpleStringProperty();

    public AlienViewModel(AlienColor alienColor){
        switch (alienColor){
            case PURPLE -> {
                imagePath.set(purple_alien_path);
            }
            case BROWN -> {
                imagePath.set(brown_alien_path);
            }
        }
    }

    public StringProperty imagePathProperty(){
        return imagePath;
    }
}

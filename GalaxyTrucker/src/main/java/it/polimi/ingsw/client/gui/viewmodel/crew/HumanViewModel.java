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

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(o == null || o.getClass() != this.getClass()) return false;
        HumanViewModel other = (HumanViewModel) o;
        return this.imagePath.get().equals(other.imagePath.get());
    }

    @Override
    public int hashCode(){
        return imagePath.get() != null ? imagePath.get().hashCode() : 0;
    }

}

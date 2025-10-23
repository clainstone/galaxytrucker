package it.polimi.ingsw.client.gui.viewmodel.crew;

import it.polimi.ingsw.model.Crew.AlienColor;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class AlienViewModel {

    private final String prefix = "/graphic/crewmembers";

    private final String purple_alien_path = getClass().getResource(prefix + "/purple_alien.png").toString();
    private final String brown_alien_path = getClass().getResource(prefix + "/brown_alien.png").toString();

    private final StringProperty imagePath = new SimpleStringProperty();

/*================================CONSTRUCTORS AREA==================================*/
    public AlienViewModel(AlienColor alienColor) {
        switch (alienColor) {
            case PURPLE -> {
                imagePath.set(purple_alien_path);
            }
            case BROWN -> {
                imagePath.set(brown_alien_path);
            }
        }
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public StringProperty imagePathProperty() {
        return imagePath;
    }

    public static AlienViewModel createAlien(AlienColor alienColor) {
        switch (alienColor) {
            case PURPLE -> {
                return new AlienViewModel(AlienColor.PURPLE);
            }
            case BROWN -> {
                return new AlienViewModel(AlienColor.BROWN);
            }
        }
        return null;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || o.getClass() != this.getClass()) return false;
        AlienViewModel other = (AlienViewModel) o;
        return this.imagePath.get().equals(other.imagePath.get());
    }

    @Override
    public int hashCode() {
        return imagePath.get() != null ? imagePath.get().hashCode() : 0;
    }

}

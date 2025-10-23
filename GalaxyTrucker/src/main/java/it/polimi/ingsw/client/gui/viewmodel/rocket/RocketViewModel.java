package it.polimi.ingsw.client.gui.viewmodel.rocket;

import it.polimi.ingsw.model.Player.RocketColor;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class RocketViewModel {

    private final String prefix = "/graphic/rockets";
    private final String redRocket = getClass().getResource(prefix + "/red.png").toString();
    private final String blueRocket = getClass().getResource(prefix + "/blue.png").toString();
    private final String yellowRocket = getClass().getResource(prefix + "/yellow.png").toString();
    private final String greenRocket = getClass().getResource(prefix + "/green.png").toString();

    private final RocketColor rocketColor;
    private final StringProperty imagePath = new SimpleStringProperty();
    private Consumer<MouseEvent> onClickDetectedCallback;

/*================================CONSTRUCTORS AREA==================================*/
    public RocketViewModel(RocketColor rocketColor) {
        switch (rocketColor) {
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
        this.rocketColor = rocketColor;
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public StringProperty imagePathProperty() {
        return imagePath;
    }

    public static RocketViewModel createRocket(RocketColor rocketColor) {
        return new RocketViewModel(rocketColor);
    }

/*================================GETTERS AREA==================================*/
    public RocketColor getRocketColor() {
        return rocketColor;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || o.getClass() != this.getClass()) return false;
        RocketViewModel other = (RocketViewModel) o;
        return this.imagePath.get().equals(other.imagePath.get());
    }

    @Override
    public int hashCode() {
        return imagePath.get() != null ? imagePath.get().hashCode() : 0;
    }


}

package it.polimi.ingsw.client.gui.viewmodel.components;

import it.polimi.ingsw.client.gui.panes.component.AlienModuleView;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.components.AlienModule;
import it.polimi.ingsw.model.components.ShipComponent;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class AlienModuleViewModel extends ShipComponentViewModel {

    private final ObjectProperty<AlienColor> color = new SimpleObjectProperty<>();

/*================================CONSTRUCTORS AREA==================================*/
    public AlienModuleViewModel(String imagePath, String id) {
        super(imagePath, id);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public ObjectProperty<AlienColor> colorProperty() {
        return color;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(ShipComponent model) {
        // First, call the superclass's updateFromModel to handle common ShipComponent properties
        super.updateFromModel(model);

        AlienModule alienModule = (AlienModule) model;
        this.color.set(alienModule.getColor());
    }


    @Override
    public AlienModuleView getView() {
        return new AlienModuleView(this);
    }
}

package it.polimi.ingsw.client.gui.viewmodel.components;

import it.polimi.ingsw.client.gui.panes.component.EngineView;
import it.polimi.ingsw.model.components.Engine;
import it.polimi.ingsw.model.components.ShipComponent;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

public class EngineViewModel extends ShipComponentViewModel {

    private final BooleanProperty isDouble = new SimpleBooleanProperty();
    private final BooleanProperty isActive = new SimpleBooleanProperty();

/*================================CONSTRUCTORS AREA==================================*/
    public EngineViewModel(String imagePath, String id) {
        super(imagePath, id);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public BooleanProperty isDoubleProperty() {
        return isDouble;
    }

    public BooleanProperty isActiveProperty() {
        return isActive;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(ShipComponent model) {
        super.updateFromModel(model);
        Engine engineModel = (Engine) model;
        this.isDouble.set(engineModel.isDouble());
        this.isActive.set(engineModel.getIsActive());
    }

    @Override
    public EngineView getView() {
        return new EngineView(this);
    }


}
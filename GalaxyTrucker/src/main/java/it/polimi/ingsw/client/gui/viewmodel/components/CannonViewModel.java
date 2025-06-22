package it.polimi.ingsw.client.gui.viewmodel.components;

import it.polimi.ingsw.client.gui.panes.component.CannonView;
import it.polimi.ingsw.model.components.Cannon;
import it.polimi.ingsw.model.components.ShipComponent;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

public class CannonViewModel extends ShipComponentViewModel {

    private final BooleanProperty isDouble = new SimpleBooleanProperty();
    private final BooleanProperty isActive = new SimpleBooleanProperty();


    public CannonViewModel(String imagePath, String id) {
        super(imagePath,id);
    }

    public BooleanProperty isDoubleProperty() {
        return isDouble;
    }

    public BooleanProperty isActiveProperty() {
        return isActive;
    }

    @Override
    public void updateFromModel(ShipComponent model) {
        super.updateFromModel(model);
        Cannon cannonModel = (Cannon) model;
        this.isDouble.set(cannonModel.isDouble());
        this.isActive.set(cannonModel.getIsActive());
    }

    @Override
    public CannonView getView(){
        return new CannonView(this);
    }

}
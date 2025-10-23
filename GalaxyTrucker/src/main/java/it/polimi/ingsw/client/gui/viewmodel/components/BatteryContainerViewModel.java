package it.polimi.ingsw.client.gui.viewmodel.components;

import it.polimi.ingsw.client.gui.panes.component.BatteryContainerView;
import it.polimi.ingsw.model.components.Battery;
import it.polimi.ingsw.model.components.ShipComponent;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class BatteryContainerViewModel extends ShipComponentViewModel {

    private final IntegerProperty maxCharge = new SimpleIntegerProperty();
    private final IntegerProperty currentCharge = new SimpleIntegerProperty();

/*================================CONSTRUCTORS AREA==================================*/
    public BatteryContainerViewModel(String imagePath, String id) {
        super(imagePath, id);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public IntegerProperty maxChargeProperty() {
        return maxCharge;
    }

    public IntegerProperty currentChargeProperty() {
        return currentCharge;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(ShipComponent model) {
        // Call the superclass's updateFromModel to handle common ShipComponent properties
        super.updateFromModel(model);

        // Update properties specific to Battery by casting the model
        Battery batteryModel = (Battery) model;
        this.maxCharge.set(batteryModel.getMaxCharge());
        this.currentCharge.set(batteryModel.getCurrentCharge());
    }

    @Override
    public BatteryContainerView getView() {
        return new BatteryContainerView(this);
    }


}
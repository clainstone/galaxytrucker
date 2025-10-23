package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.viewmodel.components.BatteryContainerViewModel;
import javafx.beans.property.IntegerProperty;
import javafx.beans.value.ChangeListener;

public class BatteryContainerView extends ShipComponentView implements ViewLifeCycle {

    private IntegerProperty batteryCounter;
    private ChangeListener<Number> changeListener;
    private BatteryContainerViewModel model;


/*================================CONSTRUCTORS AREA==================================*/
    public BatteryContainerView(BatteryContainerViewModel batteryContainerViewModel) {
        super(batteryContainerViewModel);
        model = batteryContainerViewModel;
        initialize();
        setupBindings();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void initialize() {
        batteryCounter = model.currentChargeProperty();
        for (int i = 0; i < batteryCounter.get(); i++) {
            ItemPane itemPane = getComponent(i);
            itemPane.replacePane(ItemPaneType.BATTERY);
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        batteryCounter.removeListener(changeListener);
    }

    @Override
    public void setupBindings() {
        changeListener = (obs, oldVal, newVal) -> {
            for (ItemPane item : itemPaneMap.values()) {
                item.clear();
            }
            for (int i = 0; i < newVal.intValue(); i++) {
                itemPaneMap.get(i).replacePane(ItemPaneType.BATTERY);
            }
        };
        batteryCounter.addListener(changeListener);
    }
}

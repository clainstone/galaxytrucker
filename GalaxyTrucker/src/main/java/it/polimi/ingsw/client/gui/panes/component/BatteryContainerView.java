package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.battery.BatteryView;
import it.polimi.ingsw.client.gui.viewmodel.components.BatteryContainerViewModel;
import it.polimi.ingsw.model.components.Battery;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.scene.layout.Pane;

public class BatteryContainerView extends ShipComponentView implements ViewLifeCycle {

    private IntegerProperty batteryCounter;
    private ChangeListener<Number> changeListener;
    private BatteryContainerViewModel model;


    public BatteryContainerView(BatteryContainerViewModel batteryContainerViewModel) {
        super(batteryContainerViewModel);
        model = batteryContainerViewModel;
        initialize();
        setupBindings();
    }

    @Override
    public void initialize() {
        batteryCounter = model.currentChargeProperty();
        for (int i = 0; i < batteryCounter.get(); i++) {
            ItemPane itemPane = getComponent(i);
            itemPane.replacePane(BatteryView.createBatteryView());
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
                for(ItemPane item : itemPaneMap.values()){
                    item.replacePane(new Pane());
                }
                for (int i = 0; i < newVal.intValue(); i++) {
                    itemPaneMap.get(i).replacePane(BatteryView.createBatteryView());
                }
        };
        batteryCounter.addListener(changeListener);
    }
}

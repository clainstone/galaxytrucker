package it.polimi.ingsw.client.gui.viewmodel.ship;

import it.polimi.ingsw.client.gui.ViewModelUpdatableFromPOJO;
import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.client.gui.viewmodel.components.ShipComponentViewModel;
import it.polimi.ingsw.model.Ship.ShipDiscard;
import it.polimi.ingsw.model.components.ShipComponent;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ShipDiscardViewModel implements ViewModelUpdatableFromPOJO<ShipDiscard> {

    private final ListProperty<ShipComponentViewModel> components = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final IntegerProperty numOfComponents = new SimpleIntegerProperty();
    private final BooleanProperty isFull = new SimpleBooleanProperty();
    private final BooleanProperty isEmpty = new SimpleBooleanProperty();

/*================================CONSTRUCTORS AREA==================================*/
    public ShipDiscardViewModel() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public ListProperty<ShipComponentViewModel> componentsProperty() {
        return components;
    }

    public IntegerProperty numOfComponentsProperty() {
        return numOfComponents;
    }

    public BooleanProperty isFullProperty() {
        return isFull;
    }

    public BooleanProperty isEmptyProperty() {
        return isEmpty;
    }

    public void updateTilesRegistry(ShipDiscard shipDiscard) {
        shipDiscard.getComponents().forEach(component -> {
            ComponentPoolViewModel.getInstance().addToCache(component);
        });
    }

    /**
     * Helper method to update an observable list of ShipComponentViewModels based on a list of ShipComponent models.
     *
     * @param observableList The target observable list of ViewModels to update.
     * @param modelList      The source list of ShipComponent models.
     */
    private void updateObservableList(ObservableList<ShipComponentViewModel> observableList, Iterable<ShipComponent> modelList) {
        ObservableList<ShipComponentViewModel> newViewModels = FXCollections.observableArrayList();

        if (modelList != null) {
            for (ShipComponent model : modelList) {
                if (model.getId() != null) {
                    // Use the static ComponentPoolViewModel's method to get or update the ShipComponentViewModel
                    ShipComponentViewModel vm = ComponentPoolViewModel.getInstance().getViewModel(model);
                    newViewModels.add(vm);
                }
            }
        }
        observableList.setAll(newViewModels);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(ShipDiscard model) {
        this.numOfComponents.set(model.getNumOfComponents());
        this.isFull.set(model.isFull());
        this.isEmpty.set(model.isEmpty());

        // Update the observable list of ShipComponentViewModels
        updateObservableList(this.components, model.getComponents());
    }

}

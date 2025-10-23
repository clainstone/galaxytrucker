package it.polimi.ingsw.client.gui.viewmodel.ship;

import it.polimi.ingsw.client.gui.ViewModelUpdatableFromPOJO;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipError;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableObjectValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;

public class ShipViewModel implements ViewModelUpdatableFromPOJO<Ship> {

    private final ObservableObjectValue<ShipGridViewModel> observableGrid = new SimpleObjectProperty<>(new ShipGridViewModel());
    private final ObservableObjectValue<ShipDiscardViewModel> observableDiscard = new SimpleObjectProperty<>(new ShipDiscardViewModel());
    private final ListProperty<ShipError> observableErrors = new SimpleListProperty<>(FXCollections.observableArrayList());


/*================================CONSTRUCTORS AREA==================================*/
    public ShipViewModel() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public ObservableObjectValue<ShipGridViewModel> observableGridProperty() {
        return observableGrid;
    }

    public ObservableObjectValue<ShipDiscardViewModel> observableDiscardProperty() {
        return observableDiscard;
    }

    public ListProperty<ShipError> observableErrorsProperty() {
        return observableErrors;
    }

    public void updateTilesRegistry(Ship ship) {
        observableDiscard.get().updateTilesRegistry(ship.getShipDiscart());
        observableGrid.get().updateTilesRegistry(ship.getShipGrid());
    }

    private void updateObservableList(ObservableList<ShipError> observableList, ArrayList<ShipError> modelList) {
        observableList.setAll(modelList);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(Ship pojo) {
        observableDiscard.get().updateFromModel(pojo.getShipDiscart());
        observableGrid.get().updateFromModel(pojo.getShipGrid());

        updateObservableList(observableErrors, pojo.getErrorList());
    }

}

package it.polimi.ingsw.view.gui.viewmodel.ship;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Ship.ShipGrid;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.view.gui.ViewModelUpdatableFromPOJO;
import it.polimi.ingsw.view.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.view.gui.viewmodel.components.ShipComponentViewModel;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

public class ShipGridViewModel implements ViewModelUpdatableFromPOJO<ShipGrid> {


    private final ListProperty<ShipComponentViewModel> tilesProperty = new SimpleListProperty<>(FXCollections.observableArrayList());

    public ShipGridViewModel() {

    }

    @Override
    public void updateFromModel(ShipGrid pojo) {
        ArrayList<ArrayList<ShipComponent>> components = pojo.getConfigurationNoOptional();
        ArrayList<ShipComponent> nonNull = components.stream().flatMap(Collection::stream).
                filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));

        updateObservableList(tilesProperty, nonNull);

    }

    private void updateObservableList(ObservableList<ShipComponentViewModel> observableList, ArrayList<ShipComponent> modelList){
        ArrayList<ShipComponentViewModel> vm = new ArrayList<>();
        for(ShipComponent model : modelList){
            if(model.getId() != null){
                ShipComponentViewModel vmComponent = ComponentPoolViewModel.getAndUpdateViewModel(model);
                vm.add(vmComponent);
            }
        }

        observableList.setAll(vm);
    }
}

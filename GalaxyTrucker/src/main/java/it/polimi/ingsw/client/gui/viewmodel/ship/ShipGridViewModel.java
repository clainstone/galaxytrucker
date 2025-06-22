package it.polimi.ingsw.client.gui.viewmodel.ship;

import it.polimi.ingsw.model.Ship.ShipGrid;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.client.gui.ViewModelUpdatableFromPOJO;
import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.client.gui.viewmodel.components.ShipComponentViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

public class ShipGridViewModel implements ViewModelUpdatableFromPOJO<ShipGrid> {
    private final String levelOneShipGridPath = "graphic/cardboard/cardboard-1.jpg";
    private final String levelTwoShipGridPath = "graphic/cardboard/cardboard-1b.jpg";

    private final StringProperty imagePath = new SimpleStringProperty();
    private final ListProperty<ShipComponentViewModel> tilesProperty = new SimpleListProperty<>(FXCollections.observableArrayList());

    public ShipGridViewModel() {

    }

    @Override
    public void updateFromModel(ShipGrid pojo) {
        ArrayList<ArrayList<ShipComponent>> components = pojo.getConfigurationNoOptional();
        ArrayList<ShipComponent> nonNull = components.stream().flatMap(Collection::stream).
                filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));

        updateObservableList(tilesProperty, nonNull);
        if(imagePath.get()==null){
            boolean trialGame = GameViewModel.getInstance().isTrialProperty().get();
            if(trialGame){
                imagePath.set(levelOneShipGridPath);
            }else{
                imagePath.set(levelTwoShipGridPath);
            }
        }
    }

    private void updateObservableList(ObservableList<ShipComponentViewModel> observableList, ArrayList<ShipComponent> modelList){
        ArrayList<ShipComponentViewModel> vm = new ArrayList<>();
        for(ShipComponent model : modelList){
            if(model.getId() != null){
                ShipComponentViewModel vmComponent = ComponentPoolViewModel.getInstance().getAndUpdateViewModel(model);
                vm.add(vmComponent);
            }
        }

        observableList.setAll(vm);
    }

    public ListProperty<ShipComponentViewModel> tilesProperty() {
        return tilesProperty;
    }



}

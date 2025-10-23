package it.polimi.ingsw.client.gui.viewmodel.ship;

import it.polimi.ingsw.client.gui.ViewModelUpdatableFromPOJO;
import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.client.gui.viewmodel.components.ShipComponentViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.model.Ship.ShipGrid;
import it.polimi.ingsw.model.components.ShipComponent;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

public class ShipGridViewModel implements ViewModelUpdatableFromPOJO<ShipGrid> {
    private static final Logger logger = LogManager.getLogger(ShipComponentViewModel.class);
    private final String levelOneShipGridPath = getClass().getResource("/graphic/cardboard/cardboard-1.jpg").toExternalForm();
    private final String levelTwoShipGridPath = getClass().getResource("/graphic/cardboard/cardboard-1b.jpg").toExternalForm();

    private final StringProperty imagePath = new SimpleStringProperty();
    private final ListProperty<ShipComponentViewModel> tilesProperty = new SimpleListProperty<>(FXCollections.observableArrayList());

/*================================CONSTRUCTORS AREA==================================*/
    public ShipGridViewModel() {

    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void updateTilesRegistry(ShipGrid shipGrid) {
        ArrayList<ShipComponent> nonNull = shipGrid.getConfiguration().stream().flatMap(Collection::stream).filter(Optional::isPresent).map(Optional::get).collect(Collectors.toCollection(ArrayList::new));
        nonNull.forEach(component -> {
            ComponentPoolViewModel.getInstance().addToCache(component);
        });
    }

    public ListProperty<ShipComponentViewModel> tilesProperty() {
        return tilesProperty;
    }

    private void updateObservableList(ObservableList<ShipComponentViewModel> observableList, ArrayList<ShipComponent> modelList) {
        ArrayList<ShipComponentViewModel> vm = new ArrayList<>();
        for (ShipComponent model : modelList) {
            if (model.getId() != null) {
                ShipComponentViewModel vmComponent = ComponentPoolViewModel.getInstance().getViewModel(model);
                vm.add(vmComponent);
            }
        }
        observableList.setAll(vm);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(ShipGrid pojo) {
        ArrayList<ArrayList<Optional<ShipComponent>>> components = pojo.getConfiguration();
        ArrayList<ShipComponent> nonNull = components.stream().flatMap(Collection::stream).filter(Optional::isPresent).map(Optional::get).collect(Collectors.toCollection(ArrayList::new));
        updateObservableList(tilesProperty, nonNull);
        if (imagePath.get() == null) {
            boolean trialGame = GameViewModel.getInstance().isTrialProperty().get();
            if (trialGame) {
                imagePath.set(levelOneShipGridPath);
            } else {
                imagePath.set(levelTwoShipGridPath);
            }
        }
    }


}

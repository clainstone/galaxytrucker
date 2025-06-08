package it.polimi.ingsw.view.gui.viewmodel.board;

import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Board.LightPlayer;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.HashMap;
import java.util.Map;

public class FlightRouteViewModel  {

    private static final IntegerProperty firstStartingPos = new SimpleIntegerProperty();
    private static final IntegerProperty secondStartingPos = new SimpleIntegerProperty();
    private static final IntegerProperty thirdStartingPos = new SimpleIntegerProperty();
    private static final IntegerProperty fourthStartingPos = new SimpleIntegerProperty();
    private static final IntegerProperty maxPos = new SimpleIntegerProperty();
    private static final ListProperty<LightPlayerViewModel> playersOrderList = new SimpleListProperty<>(FXCollections.observableArrayList());

    // Internal registry for managing LightPlayerViewModel instances by player name
    private static final Map<String, LightPlayerViewModel> playerViewModelRegistry = new HashMap<>();


    private FlightRouteViewModel() {

    }

    public static IntegerProperty firstStartingPosProperty() {
        return firstStartingPos;
    }

    public static IntegerProperty secondStartingPosProperty() {
        return secondStartingPos;
    }

    public static IntegerProperty thirdStartingPosProperty() {
        return thirdStartingPos;
    }

    public static IntegerProperty fourthStartingPosProperty() {
        return fourthStartingPos;
    }

    public static IntegerProperty maxPosProperty() {
        return maxPos;
    }

    public static ListProperty<LightPlayerViewModel> playersOrderListProperty() {
        return playersOrderList;
    }


    public static void updateFromModel(FlightRoute model) {
        firstStartingPos.set(model.getFirstStartingPos());
        secondStartingPos.set(model.getSecondStartingPos());
        thirdStartingPos.set(model.getThirdStartingPos());
        fourthStartingPos.set(model.getFourthStartingPos());
        maxPos.set(model.getMaxPos());

        // Update the list of LightPlayerViewModels
        updateObservableList(model.getPlayersOrderList());
    }

    /**
     * Helper method to update an observable list of LightPlayerViewModels based on a list of LightPlayer models.
     * It reuses existing ViewModels or creates new ones as needed, managing them in the registry.
     *
     * @param modelList The source list of LightPlayer models.
     */
    private static void updateObservableList(Iterable<LightPlayer> modelList) {

        ObservableList<LightPlayerViewModel> newViewModels = FXCollections.observableArrayList();

        if (modelList != null) {
            for (LightPlayer model : modelList) {
                if (model.getPlayerName() != null) {
                    LightPlayerViewModel vm = getOrCreateLightPlayerViewModel(model);
                    newViewModels.add(vm);
                }
            }
        }
        FlightRouteViewModel.playersOrderList.setAll(newViewModels);
    }

    /**
     * Retrieves an existing LightPlayerViewModel from the registry or creates a new one
     * if it doesn't already exist for the given LightPlayer model.
     * It then updates the ViewModel's properties from the model.
     *
     * @param model The LightPlayer model for which to get or create a ViewModel.
     * @return The corresponding LightPlayerViewModel instance.
     */
    private static LightPlayerViewModel getOrCreateLightPlayerViewModel(LightPlayer model) {
        String playerName = model.getPlayerName();
        LightPlayerViewModel vm = playerViewModelRegistry.get(playerName);

        if (vm == null) {
            vm = new LightPlayerViewModel();
            playerViewModelRegistry.put(playerName, vm);
        }
        // Always update the ViewModel's properties
        vm.updateFromModel(model);
        return vm;
    }
}

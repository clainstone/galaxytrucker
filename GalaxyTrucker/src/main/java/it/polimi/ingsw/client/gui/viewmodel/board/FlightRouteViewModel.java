package it.polimi.ingsw.client.gui.viewmodel.board;

import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Board.LightPlayer;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.HashMap;
import java.util.Map;

public class FlightRouteViewModel {

    private static FlightRouteViewModel instance;

    private final String prefix = "/graphic/cardboard";

    private final String levelOneFlightBoard = getClass().getResource(prefix + "/cardboard-3.png").toString();
    private final String levelTwoFlightBoard = getClass().getResource(prefix + "/cardboard-5.png").toString();
    private final IntegerProperty firstStartingPos = new SimpleIntegerProperty();
    private final IntegerProperty secondStartingPos = new SimpleIntegerProperty();
    private final IntegerProperty thirdStartingPos = new SimpleIntegerProperty();
    private final IntegerProperty fourthStartingPos = new SimpleIntegerProperty();
    private final IntegerProperty maxPos = new SimpleIntegerProperty();
    private final ListProperty<LightPlayerViewModel> playersOrderList = new SimpleListProperty<>(FXCollections.observableArrayList());
    // Internal registry for managing LightPlayerViewModel instances by player name
    private final Map<String, LightPlayerViewModel> playerViewModelRegistry = new HashMap<>();
    private StringProperty imagePath = new SimpleStringProperty();
    private boolean firstTime = true;


/*================================CONSTRUCTORS AREA==================================*/
    private FlightRouteViewModel() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void reset() {
        playerViewModelRegistry.clear();
        playersOrderList.clear();
        firstTime = true;
        playerViewModelRegistry.clear();
        instance = null;
    }

    public IntegerProperty firstStartingPosProperty() {
        return firstStartingPos;
    }

    public IntegerProperty secondStartingPosProperty() {
        return secondStartingPos;
    }

    public IntegerProperty thirdStartingPosProperty() {
        return thirdStartingPos;
    }

    public IntegerProperty fourthStartingPosProperty() {
        return fourthStartingPos;
    }

    public IntegerProperty maxPosProperty() {
        return maxPos;
    }

    public StringProperty imagePathProperty() {
        return imagePath;
    }

    public ListProperty<LightPlayerViewModel> playersOrderListProperty() {
        return playersOrderList;
    }

    public void updateFromModel(FlightRoute model) {
        firstStartingPos.set(model.getFirstStartingPos());
        secondStartingPos.set(model.getSecondStartingPos());
        thirdStartingPos.set(model.getThirdStartingPos());
        fourthStartingPos.set(model.getFourthStartingPos());
        maxPos.set(model.getMaxPos());
        // Update the list of LightPlayerViewModels
        updateObservableList(model.getPlayersOrderList());

        if (GameViewModel.getInstance().isTrialProperty().get()) {
            imagePath.set(levelOneFlightBoard);
        } else {
            imagePath.set(levelTwoFlightBoard);
        }
        firstTime = false;
    }

    public void setImagePath() {
        if (GameViewModel.getInstance().isTrialProperty().get()) {
            imagePath.set(levelOneFlightBoard);
        } else {
            imagePath.set(levelTwoFlightBoard);
        }
    }

/*================================GETTERS AREA==================================*/
    public static FlightRouteViewModel getInstance() {
        if (instance == null) {
            instance = new FlightRouteViewModel();
        }
        return instance;
    }

    /**
     * Helper method to update an observable list of LightPlayerViewModels based on a list of LightPlayer models.
     * It reuses existing ViewModels or creates new ones as needed, managing them in the registry.
     *
     * @param modelList The source list of LightPlayer models.
     */
    private void updateObservableList(Iterable<LightPlayer> modelList) {

        ObservableList<LightPlayerViewModel> newViewModels = FXCollections.observableArrayList();

        if (modelList != null) {
            for (LightPlayer model : modelList) {
                if (model.getPlayerName() != null) {
                    LightPlayerViewModel vm = getOrCreateLightPlayerViewModel(model);
                    newViewModels.add(vm);
                }
            }
        }
        playersOrderList.setAll(newViewModels);
    }

    /**
     * Retrieves an existing LightPlayerViewModel from the registry or creates a new one
     * if it doesn't already exist for the given LightPlayer model.
     * It then updates the LocalModel's properties from the model.
     *
     * @param model The LightPlayer model for which to get or create a LocalModel.
     * @return The corresponding LightPlayerViewModel instance.
     */
    private LightPlayerViewModel getOrCreateLightPlayerViewModel(LightPlayer model) {
        String playerName = model.getPlayerName();
        LightPlayerViewModel vm = playerViewModelRegistry.get(playerName);

        if (vm == null) {
            vm = new LightPlayerViewModel();
            playerViewModelRegistry.put(playerName, vm);
        }
        // Always update the LocalModel's properties
        vm.updateFromModel(model);
        return vm;
    }
}

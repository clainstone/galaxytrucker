package it.polimi.ingsw.client.gui.viewmodel.game;


import it.polimi.ingsw.client.gui.viewmodel.board.FlightBoardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.gamecontextbean.GameContextBeanViewModel;
import it.polimi.ingsw.client.gui.viewmodel.player.PlayerViewModel;
import it.polimi.ingsw.client.gui.viewmodel.ship.ShipViewModel;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GameViewModel {
    private static GameViewModel instance;
    private final ListProperty<PlayerViewModel> activePlayerList = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final ListProperty<PlayerViewModel> defeatedPlayersList = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final BooleanProperty isTrial = new SimpleBooleanProperty();

    // Internal registry for managing PlayerViewModel instances by nickname
    private final Map<String, PlayerViewModel> playerViewModelRegistry = new HashMap<>();


/*================================CONSTRUCTORS AREA==================================*/
    private GameViewModel() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public static void start() {
        instance = new GameViewModel();
        FlightBoardViewModel.start();
    }

    public void reset() {
        playerViewModelRegistry.clear();
        activePlayerList.clear();
        defeatedPlayersList.clear();
        isTrial.set(false);
        FlightBoardViewModel.getInstance().reset();
        GameContextBeanViewModel.getInstance().reset();
        instance = null;
    }

    public ListProperty<PlayerViewModel> activePlayerListProperty() {
        return activePlayerList;
    }

    public ListProperty<PlayerViewModel> defeatedPlayersListProperty() {
        return defeatedPlayersList;
    }

    public BooleanProperty isTrialProperty() {
        return isTrial;
    }

    public void updateFromModel(Game model) {

        if (model != null) {

            updateTilesRegistry(model);

            //Update direct properties
            isTrial.set(model.getIsTrial());

            // Update nested ViewModels
            FlightBoardViewModel.getInstance().updateFromModel(model.getFlightBoard());
            GameContextBeanViewModel.getInstance().updateFromModel(model.getGameContextBean());

            // Update lists of PlayerViewModels
            updatePlayerList(activePlayerList, model.getActivePlayerList());
            updatePlayerList(defeatedPlayersList, model.getDefeatedPlayersList());
        }
    }

    public PlayerViewModel getPlayerViewModel(String nickname) {
        return playerViewModelRegistry.get(nickname);
    }

    public ShipViewModel getShipViewModel(String nickname) {
        PlayerViewModel playerViewModel = playerViewModelRegistry.get(nickname);
        if (playerViewModel != null) {
            return playerViewModel.shipProperty().get();
        }
        return null;
    }

/*================================GETTERS AREA==================================*/
    public static GameViewModel getInstance() {
        if (instance == null) {
            start();
        }
        return instance;
    }

    public ArrayList<String> getAllPlayersNick() {
        return new ArrayList<>(playerViewModelRegistry.keySet());
    }

//*================================SETTERS AREA==================================*/
    public void setIsTrial(boolean trial) {
        isTrial.set(trial);
    }

    private void updateTilesRegistry(Game model) {
        for (PlayerViewModel playerViewModel : activePlayerList.get()) {
            if (playerViewModel != null) {
                playerViewModel.updateTilesRegistry(model.getPlayerByNickname(playerViewModel.nicknameProperty().get()));
            }
        }
        for (PlayerViewModel playerViewModel : defeatedPlayersList.get()) {
            if (playerViewModel != null) {
                playerViewModel.updateTilesRegistry(model.getPlayerByNickname(playerViewModel.nicknameProperty().get()));
            }
        }
    }

    /**
     * Helper method to update an observable list of PlayerViewModels.
     *
     * @param observableList The target observable list of PlayerViewModels.
     * @param modelList      The source list of Player models.
     */
    private void updatePlayerList(ObservableList<PlayerViewModel> observableList, ArrayList<Player> modelList) {

        ObservableList<PlayerViewModel> newViewModels = FXCollections.observableArrayList();

        if (modelList != null) {
            for (Player modelPlayer : modelList) {
                if (modelPlayer.getNickname() != null) {
                    PlayerViewModel playerVm = getOrCreatePlayerViewModel(modelPlayer);
                    newViewModels.add(playerVm);
                }
            }
        }
        observableList.setAll(newViewModels);
    }

    /**
     * Retrieves an existing PlayerViewModel from the registry or creates a new one
     * if it doesn't already exist for the given Player model.
     * It then updates the LocalModel's properties from the model.
     *
     * @param model The Player model for which to get or create a LocalModel.
     * @return The corresponding PlayerViewModel instance.
     */
    private PlayerViewModel getOrCreatePlayerViewModel(Player model) {
        String nickname = model.getNickname();
        PlayerViewModel vm = playerViewModelRegistry.get(nickname);

        if (vm == null) {
            vm = new PlayerViewModel();
            playerViewModelRegistry.put(nickname, vm);
        }
        // Always update the LocalModel's properties
        vm.updateFromModel(model);
        return vm;
    }
}
package it.polimi.ingsw.client.gui.viewmodel.game;


import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightBoardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.gamecontextbean.GameContextBeanViewModel;
import it.polimi.ingsw.client.gui.viewmodel.player.PlayerViewModel;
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

    private static final ListProperty<PlayerViewModel> activePlayerList = new SimpleListProperty<>(FXCollections.observableArrayList());
    private static final ListProperty<PlayerViewModel> defeatedPlayersList = new SimpleListProperty<>(FXCollections.observableArrayList());
    private static final BooleanProperty isTrial = new SimpleBooleanProperty();

    // Internal registry for managing PlayerViewModel instances by nickname
    private static final Map<String, PlayerViewModel> playerViewModelRegistry = new HashMap<>();


    private GameViewModel(){

    }

    public static void start() {
        FlightBoardViewModel.start();
    }


    public static ListProperty<PlayerViewModel> activePlayerListProperty() {
        return activePlayerList;
    }

    public static ListProperty<PlayerViewModel> defeatedPlayersListProperty() {
        return defeatedPlayersList;
    }

    public static BooleanProperty isTrialProperty() {
        return isTrial;
    }

    public static void setIsTrial(boolean trial){
        isTrial.set(trial);
    }



    public static void updateFromModel(Game model) {
        //Update direct properties
        isTrial.set(model.getIsTrial());

        // Update nested ViewModels
        FlightBoardViewModel.updateFromModel(model.getFlightBoard());
        GameContextBeanViewModel.updateFromModel(model.getGameContextBean());

        // Update lists of PlayerViewModels
        updatePlayerList(activePlayerList, model.getActivePlayerList());
        updatePlayerList(defeatedPlayersList, model.getDefeatedPlayersList());
    }

    /**
     * Helper method to update an observable list of PlayerViewModels.
     *
     * @param observableList The target observable list of PlayerViewModels.
     * @param modelList      The source list of Player models.
     */
    private static void updatePlayerList(ObservableList<PlayerViewModel> observableList, ArrayList<Player> modelList) {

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
    private static PlayerViewModel getOrCreatePlayerViewModel(Player model) {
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
package it.polimi.ingsw.client.gui.viewmodel.player;

import it.polimi.ingsw.client.gui.ViewModelUpdatableFromPOJO;
import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.client.gui.viewmodel.components.ShipComponentViewModel;
import it.polimi.ingsw.client.gui.viewmodel.rocket.RocketViewModel;
import it.polimi.ingsw.client.gui.viewmodel.ship.ShipViewModel;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Player.Player;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;

public class PlayerViewModel implements ViewModelUpdatableFromPOJO<Player> {


    private final StringProperty nickname = new SimpleStringProperty();
    private final IntegerProperty credits = new SimpleIntegerProperty();
    private final ObjectProperty<ShipViewModel> ship = new SimpleObjectProperty<>(new ShipViewModel());
    private final ObjectProperty<PlayerHandViewModel> playerHand = new SimpleObjectProperty<>(new PlayerHandViewModel());
    private final BooleanProperty playerIsOnline = new SimpleBooleanProperty();
    private final ObjectProperty<RocketViewModel> rocketViewModel = new SimpleObjectProperty<>();
    private final ObjectProperty<ShipComponentViewModel> lastPlacedComponent = new SimpleObjectProperty<>();
    private final ObjectProperty<Planet> chosenPlanet = new SimpleObjectProperty<>();
    private final BooleanProperty decidedToLand = new SimpleBooleanProperty();
    private final BooleanProperty hasLost = new SimpleBooleanProperty();
    private final IntegerProperty shotsCoordinate = new SimpleIntegerProperty();
    private final ObjectProperty<Direction> shotsDirection = new SimpleObjectProperty<>();
    private final IntegerProperty crewMembersToBeRemoved = new SimpleIntegerProperty();
    private final IntegerProperty batteryToBeRemoved = new SimpleIntegerProperty();
    private final BooleanProperty acceptedReward = new SimpleBooleanProperty();
    private final ObjectProperty<ScoreBoardViewModel> scoreBoard = new SimpleObjectProperty<>(new ScoreBoardViewModel());
    private final ListProperty<Goods> goodsToLoad = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final ListProperty<Goods> mostValuableGoods = new SimpleListProperty<>(FXCollections.observableArrayList());


/*================================CONSTRUCTORS AREA==================================*/
    public PlayerViewModel() {

    }

/*================================PUBBLIC METHODS AREA==================================*/
    public StringProperty nicknameProperty() {
        return nickname;
    }

    public IntegerProperty creditsProperty() {
        return credits;
    }

    public ObjectProperty<ShipViewModel> shipProperty() {
        return ship;
    }

    public ObjectProperty<PlayerHandViewModel> playerHandProperty() {
        return playerHand;
    }

    public BooleanProperty playerIsOnlineProperty() {
        return playerIsOnline;
    }

    public ObjectProperty<RocketViewModel> rocketColorProperty() {
        return rocketViewModel;
    }

    public ObjectProperty<ShipComponentViewModel> lastPlacedComponentProperty() {
        return lastPlacedComponent;
    }

    public ObjectProperty<Planet> chosenPlanetProperty() {
        return chosenPlanet;
    }

    public BooleanProperty decidedToLandProperty() {
        return decidedToLand;
    }

    public BooleanProperty hasLostProperty() {
        return hasLost;
    }

    public IntegerProperty shotsCoordinateProperty() {
        return shotsCoordinate;
    }

    public ObjectProperty<Direction> shotsDirectionProperty() {
        return shotsDirection;
    }

    public IntegerProperty crewMembersToBeRemovedProperty() {
        return crewMembersToBeRemoved;
    }

    public IntegerProperty batteryToBeRemovedProperty() {
        return batteryToBeRemoved;
    }

    public BooleanProperty acceptedRewardProperty() {
        return acceptedReward;
    }

    public ObjectProperty<ScoreBoardViewModel> scoreBoardProperty() {
        return scoreBoard;
    }

    public ListProperty<Goods> goodsToLoadProperty() {
        return goodsToLoad;
    }

    public ListProperty<Goods> mostValuableGoodsProperty() {
        return mostValuableGoods;
    }

    public void updateTilesRegistry(Player player) {
        ComponentPoolViewModel.getInstance().addToCache(player.getLastPlacedComponent());
        playerHand.get().updateTilesRegistry(player.getPlayerHand());
        ship.get().updateTilesRegistry(player.getShip());
    }

    /**
     * Helper method to update an observable list from a model list.
     */
    private <T> void updateObservableList(ObservableList<T> observableList, ArrayList<T> modelList) {
        if (modelList != null) {
            observableList.setAll(modelList);
        } else {
            observableList.clear();
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(Player model) {
        // Update direct properties
        this.nickname.set(model.getNickname());
        this.credits.set(model.getCredits());
        this.playerIsOnline.set(model.getPlayerIsOnline());
        if (model.getRocketColor() != null)
            this.rocketViewModel.set(RocketViewModel.createRocket(model.getRocketColor()));
        this.chosenPlanet.set(model.getChosenPlanet());
        this.decidedToLand.set(model.getDecidedToLand());
        this.hasLost.set(model.hasLost());
        this.shotsCoordinate.set(model.getShotsCoordinate());
        this.shotsDirection.set(model.getShotsDirection());
        this.crewMembersToBeRemoved.set(model.getCrewMembersToBeRemoved());
        this.batteryToBeRemoved.set(model.getBatteryToBeRemoved());
        this.acceptedReward.set(model.getAcceptedReward());

        // Update nested ViewModels
        this.ship.get().updateFromModel(model.getShip());
        this.playerHand.get().updateFromModel(model.getPlayerHand());
        this.scoreBoard.get().updateFromModel(model.getScoreBoard());


        // Update lastPlacedComponent (ShipComponentViewModel)
        if (model.getLastPlacedComponent() != null) {
            // Use the static ComponentPoolViewModel's method to get/update the ShipComponentViewModel
            ShipComponentViewModel lastPlacedVm = ComponentPoolViewModel.getInstance().getViewModel(model.getLastPlacedComponent());
            this.lastPlacedComponent.set(lastPlacedVm);
        } else {
            this.lastPlacedComponent.set(null);
        }

        // Update list properties
        if (model.getGoodsToLoad() != null) updateObservableList(this.goodsToLoad, model.getGoodsToLoad());
        if (model.getMostValuableGoods() != null)
            updateObservableList(this.mostValuableGoods, model.getMostValuableGoods());
    }

}

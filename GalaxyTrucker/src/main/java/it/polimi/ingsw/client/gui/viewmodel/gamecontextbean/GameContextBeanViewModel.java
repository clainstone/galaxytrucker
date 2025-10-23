package it.polimi.ingsw.client.gui.viewmodel.gamecontextbean;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightBoardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.rocket.RocketViewModel;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.Planet;
import javafx.beans.property.*;
import javafx.collections.FXCollections;

public class GameContextBeanViewModel {

    private static GameContextBeanViewModel instance;

    private final StringProperty firstDeckHolder = new SimpleStringProperty();
    private final StringProperty secondDeckHolder = new SimpleStringProperty();
    private final StringProperty thirdDeckHolder = new SimpleStringProperty();
    private final MapProperty<Integer, Planet> remainingPlanet = new SimpleMapProperty<>(FXCollections.observableHashMap());
    private final ListProperty<RocketViewModel> remainingRocketColor = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final BooleanProperty someoneSaidStart = new SimpleBooleanProperty();
    private final IntegerProperty currentTimerPosition = new SimpleIntegerProperty();
    private final ObjectProperty<CardViewModel> currentCard = new SimpleObjectProperty<>();

/*================================CONSTRUCTORS AREA==================================*/
    private GameContextBeanViewModel() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public StringProperty firstDeckHolderProperty() {
        return firstDeckHolder;
    }

    public StringProperty secondDeckHolderProperty() {
        return secondDeckHolder;
    }

    public StringProperty thirdDeckHolderProperty() {
        return thirdDeckHolder;
    }

    public MapProperty<Integer, Planet> remainingPlanetProperty() {
        return remainingPlanet;
    }

    public ListProperty<RocketViewModel> remainingRocketColorProperty() {
        return remainingRocketColor;
    }

    public BooleanProperty someoneSaidStartProperty() {
        return someoneSaidStart;
    }

    public IntegerProperty currentTimerPositionProperty() {
        return currentTimerPosition;
    }

    public ObjectProperty<CardViewModel> currentCardProperty() {
        return currentCard;
    }

    public void reset() {
        firstDeckHolder.set(null);
        secondDeckHolder.set(null);
        thirdDeckHolder.set(null);
        remainingPlanet.clear();
        remainingRocketColor.clear();
        someoneSaidStart.set(false);
        currentTimerPosition.set(0);
        currentCard.set(null);
        instance = null;
    }

    public void updateFromModel(GameContextBean model) {
        firstDeckHolder.set(model.getFirstDeckHolder());
        secondDeckHolder.set(model.getSecondDeckHolder());
        thirdDeckHolder.set(model.getThirdDeckHolder());
        someoneSaidStart.set(model.getSomeoneSaidStart());
        currentTimerPosition.set(model.getCurrentTimerPosition());

        // Update MapProperty
        if (model.getRemainingPlanet() != null) {
            remainingPlanet.set(FXCollections.observableMap(model.getRemainingPlanet()));
        } else {
            remainingPlanet.clear();
        }

        // Update ListProperty
        if (model.getRemainingRocketColor() != null) {
            remainingRocketColor.clear();
            remainingRocketColor.setAll(model.getRemainingRocketColor().stream().map(RocketViewModel::createRocket).toList());
        } else {
            remainingRocketColor.clear();
        }

        // Update currentCard (CardViewModel)
        if (model.getCurrentCard() != null) {
            Card currentCardModel = model.getCurrentCard();
            CardViewModel vm = FlightBoardViewModel.getInstance().getAndUpdateViewModel(currentCardModel);
            currentCard.set(vm);
        } else {
            currentCard.set(null);
        }
    }

/*================================GETTERS AREA==================================*/
    public static GameContextBeanViewModel getInstance() {
        if (instance == null) {
            instance = new GameContextBeanViewModel();
        }
        return instance;
    }


}

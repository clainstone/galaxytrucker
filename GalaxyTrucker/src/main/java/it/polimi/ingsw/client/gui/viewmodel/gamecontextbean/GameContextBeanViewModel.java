package it.polimi.ingsw.client.gui.viewmodel.gamecontextbean;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightBoardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import javafx.beans.property.*;
import javafx.collections.FXCollections;

public class GameContextBeanViewModel {

    private static final StringProperty firstDeckHolder = new SimpleStringProperty();
    private static final StringProperty secondDeckHolder = new SimpleStringProperty();
    private static final StringProperty thirdDeckHolder = new SimpleStringProperty();
    private static final MapProperty<Integer, Planet> remainingPlanet = new SimpleMapProperty<>(FXCollections.observableHashMap());
    private static final ListProperty<RocketColor> remainingRocketColor = new SimpleListProperty<>(FXCollections.observableArrayList());
    private static final BooleanProperty someoneSaidStart = new SimpleBooleanProperty();
    private static final IntegerProperty currentTimerPosition = new SimpleIntegerProperty();
    private static final ObjectProperty<CardViewModel> currentCard = new SimpleObjectProperty<>();

    private GameContextBeanViewModel() {

    }

    public static StringProperty firstDeckHolderProperty() {
        return firstDeckHolder;
    }

    public static StringProperty secondDeckHolderProperty() {
        return secondDeckHolder;
    }

    public static StringProperty thirdDeckHolderProperty() {
        return thirdDeckHolder;
    }

    public static MapProperty<Integer, Planet> remainingPlanetProperty() {
        return remainingPlanet;
    }

    public static ListProperty<RocketColor> remainingRocketColorProperty() {
        return remainingRocketColor;
    }

    public static BooleanProperty someoneSaidStartProperty() {
        return someoneSaidStart;
    }

    public static IntegerProperty currentTimerPositionProperty() {
        return currentTimerPosition;
    }

    public static ObjectProperty<CardViewModel> currentCardProperty() {
        return currentCard;
    }


    public static void updateFromModel(GameContextBean model) {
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
            remainingRocketColor.setAll(model.getRemainingRocketColor());
        } else {
            remainingRocketColor.clear();
        }

        // Update currentCard (CardViewModel)
        if (model.getCurrentCard() != null) {

            Card currentCardModel = model.getCurrentCard();
            CardViewModel vm = FlightBoardViewModel.getAndUpdateViewModel(currentCardModel);
            currentCard.set(vm);
        } else {
            currentCard.set(null);
        }
    }


}

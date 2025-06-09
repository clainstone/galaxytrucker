package it.polimi.ingsw.client.gui.viewmodel.board;


import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.client.gui.utils.CardPicLoader;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.client.gui.viewmodel.deck.SmallDeckViewModel;
import javafx.beans.property.*;
import javafx.beans.value.ObservableObjectValue;

import java.util.HashMap;
import java.util.Map;

public class FlightBoardViewModel {

    private static final String levelOneBoardPath = "graphic/cardboard/cardboard-3.png";
    private static final String levelTwoBoardPath = "graphic/cardboard/cardboard-5.png";

    private static final StringProperty imagePath = new SimpleStringProperty();

    private static final BooleanProperty isTrialRunFlightBoard = new SimpleBooleanProperty();
    private static final ObjectProperty<SmallDeckViewModel> firstObservableDeck = new SimpleObjectProperty<>(new SmallDeckViewModel());
    private static final ObjectProperty<SmallDeckViewModel> secondObservableDeck = new SimpleObjectProperty<>(new SmallDeckViewModel());
    private static final ObjectProperty<SmallDeckViewModel> thirdObservableDeck = new SimpleObjectProperty<>(new SmallDeckViewModel());
    private static final ObjectProperty<SmallDeckViewModel> fourthObservableDeck = new SimpleObjectProperty<>(new SmallDeckViewModel());
    private static final ObjectProperty<SmallDeckViewModel> gameObservableDeck = new SimpleObjectProperty<>(new SmallDeckViewModel());

    private static final Map<String, CardViewModel> cardsViewModelRegistry = new HashMap<>();

    private FlightBoardViewModel(){

    }

    public static void start() {
        initializeMappings();
        ComponentPoolViewModel.start();
    }


    // Getter for firstObservableDeck Property
    public static ObservableObjectValue<SmallDeckViewModel> firstObservableDeckProperty() {
        return firstObservableDeck;
    }

    // Getter for secondObservableDeck Property
    public static ObservableObjectValue<SmallDeckViewModel> secondObservableDeckProperty() {
        return secondObservableDeck;
    }

    // Getter for thirdObservableDeck Property
    public static ObservableObjectValue<SmallDeckViewModel> thirdObservableDeckProperty() {
        return thirdObservableDeck;
    }

    // Getter for fourthObservableDeck Property
    public static ObservableObjectValue<SmallDeckViewModel> fourthObservableDeckProperty() {
        return fourthObservableDeck;
    }

    // Getter for gameObservableDeck Property
    public static ObservableObjectValue<SmallDeckViewModel> gameObservableDeckProperty() {
        return gameObservableDeck;
    }

    public static BooleanProperty isTrialRunFlightBoardProperty() {
        return isTrialRunFlightBoard;
    }


    public static void updateFromModel(FlightBoard model) {
        // Update nested ViewModels
        DiceViewModel.updateFromModel(model.getDice());
        FlightRouteViewModel.updateFromModel(model.getFlightRoute());

        // Update static ComponentPoolViewModel
        ComponentPoolViewModel.updateFromModel(model.getComponentPool());
        firstObservableDeck.get().updateFromModel(model.getFirstDeck());
        secondObservableDeck.get().updateFromModel(model.getSecondDeck());
        thirdObservableDeck.get().updateFromModel(model.getThirdDeck());

        gameObservableDeck.get().updateFromModel(model.getGameDeck());

        // Update direct properties
        isTrialRunFlightBoard.set(model.getIsTrialRunFlightBoard());

        if(imagePath.get()==null){
            if(model.getIsTrialRunFlightBoard()){
                imagePath.set(levelOneBoardPath);
            }
            else imagePath.set(levelTwoBoardPath);
        }
    }

    public static CardViewModel getAndUpdateViewModel(Card model) {
        String id = model.getUniqueID();
        CardViewModel vm = cardsViewModelRegistry.get(id);
        vm.updateOnceFromModel(model);
        return vm;
    }

    public static CardViewModel getViewModel(String id) {
        return cardsViewModelRegistry.get(id);
    }

    private static void initializeMappings() {
        HashMap<String, String> cardIdToPathHashMap;
        CardPicLoader picLoader = new CardPicLoader();
        picLoader.deserialize();
        cardIdToPathHashMap = picLoader.getCardIdToPath();
        for (Map.Entry<String, String> entry : cardIdToPathHashMap.entrySet()) {

            cardsViewModelRegistry.put(entry.getKey(), new CardViewModel(entry.getValue(), entry.getKey()));
        }
    }

}

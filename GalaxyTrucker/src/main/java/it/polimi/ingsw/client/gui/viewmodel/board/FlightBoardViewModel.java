package it.polimi.ingsw.client.gui.viewmodel.board;


import it.polimi.ingsw.client.gui.utils.CardPicLoader;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.client.gui.viewmodel.deck.SmallDeckViewModel;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Card.Card;
import javafx.beans.property.*;
import javafx.beans.value.ObservableObjectValue;

import java.util.HashMap;
import java.util.Map;

public class FlightBoardViewModel {

    private static final Map<String, CardViewModel> cardsViewModelRegistry = new HashMap<>();
    private static FlightBoardViewModel instance;
    private final String levelOneBoardPath = getClass().getResource("/graphic/cardboard/cardboard-3.png").toExternalForm();
    private final String levelTwoBoardPath = getClass().getResource("/graphic/cardboard/cardboard-5.png").toExternalForm();
    private final StringProperty imagePath = new SimpleStringProperty();
    private final BooleanProperty isTrialRunFlightBoard = new SimpleBooleanProperty();
    private final ObjectProperty<SmallDeckViewModel> firstObservableDeck = new SimpleObjectProperty<>(new SmallDeckViewModel());
    private final ObjectProperty<SmallDeckViewModel> secondObservableDeck = new SimpleObjectProperty<>(new SmallDeckViewModel());
    private final ObjectProperty<SmallDeckViewModel> thirdObservableDeck = new SimpleObjectProperty<>(new SmallDeckViewModel());
    private final ObjectProperty<SmallDeckViewModel> fourthObservableDeck = new SimpleObjectProperty<>(new SmallDeckViewModel());
    private final ObjectProperty<SmallDeckViewModel> gameObservableDeck = new SimpleObjectProperty<>(new SmallDeckViewModel());

/*================================CONSTRUCTORS AREA==================================*/
    private FlightBoardViewModel() {
        initializeMappings();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public static void start() {
        instance = new FlightBoardViewModel();
    }

    public void reset() {
        imagePath.set(null);
        isTrialRunFlightBoard.set(false);
        firstObservableDeck.get().reset();
        secondObservableDeck.get().reset();
        thirdObservableDeck.get().reset();
        fourthObservableDeck.get().reset();
        gameObservableDeck.get().reset();
        ComponentPoolViewModel.getInstance().reset();
        cardsViewModelRegistry.clear();
        FlightRouteViewModel.getInstance().reset();
        instance = null;
    }

    // Getter for firstObservableDeck Property
    public ObservableObjectValue<SmallDeckViewModel> firstObservableDeckProperty() {
        return firstObservableDeck;
    }

    // Getter for secondObservableDeck Property
    public ObservableObjectValue<SmallDeckViewModel> secondObservableDeckProperty() {
        return secondObservableDeck;
    }

    // Getter for thirdObservableDeck Property
    public ObservableObjectValue<SmallDeckViewModel> thirdObservableDeckProperty() {
        return thirdObservableDeck;
    }

    // Getter for fourthObservableDeck Property
    public ObservableObjectValue<SmallDeckViewModel> fourthObservableDeckProperty() {
        return fourthObservableDeck;
    }

    // Getter for gameObservableDeck Property
    public ObservableObjectValue<SmallDeckViewModel> gameObservableDeckProperty() {
        return gameObservableDeck;
    }

    public BooleanProperty isTrialRunFlightBoardProperty() {
        return isTrialRunFlightBoard;
    }

    public void updateFromModel(FlightBoard model) {
        // Update nested ViewModels
        DiceViewModel.getInstance().updateFromModel(model.getDice());
        FlightRouteViewModel.getInstance().updateFromModel(model.getFlightRoute());

        // Update static ComponentPoolViewModel
        ComponentPoolViewModel.getInstance().updateFromModel(model.getComponentPool());
        if (!model.getIsTrialRunFlightBoard()) {
            firstObservableDeck.get().updateFromModel(model.getFirstDeck());
            secondObservableDeck.get().updateFromModel(model.getSecondDeck());
            thirdObservableDeck.get().updateFromModel(model.getThirdDeck());
        }
        gameObservableDeck.get().updateFromModel(model.getGameDeck());

        // Update direct properties
        isTrialRunFlightBoard.set(model.getIsTrialRunFlightBoard());
        if (model.getIsTrialRunFlightBoard()) {
            imagePath.set(levelOneBoardPath);
        } else imagePath.set(levelTwoBoardPath);

    }

    public CardViewModel getAndUpdateViewModel(Card model) {
        String id = model.getUniqueID();
        CardViewModel vm = cardsViewModelRegistry.get(id);
        vm.updateOnceFromModel(model);
        return vm;
    }

    public CardViewModel getViewModel(String id) {
        return cardsViewModelRegistry.get(id);
    }

/*================================GETTERS AREA==================================*/
    public static FlightBoardViewModel getInstance() {
        if (instance == null) instance = new FlightBoardViewModel();
        return instance;
    }

    private void initializeMappings() {
        HashMap<String, String> cardIdToPathHashMap;
        CardPicLoader picLoader = new CardPicLoader();
        picLoader.deserialize();
        cardIdToPathHashMap = picLoader.getCardIdToPath();
        for (Map.Entry<String, String> entry : cardIdToPathHashMap.entrySet()) {

            cardsViewModelRegistry.put(entry.getKey(), new CardViewModel(entry.getValue(), entry.getKey()));
        }
    }

}

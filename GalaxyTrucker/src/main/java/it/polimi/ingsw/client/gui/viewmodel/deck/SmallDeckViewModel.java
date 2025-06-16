package it.polimi.ingsw.client.gui.viewmodel.deck;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.client.gui.ViewModelUpdatableFromPOJO;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightBoardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SmallDeckViewModel implements ViewModelUpdatableFromPOJO<SmallDeck> {


    private final ListProperty<CardViewModel> cardsProperty = new SimpleListProperty<>(FXCollections.observableArrayList());

    public SmallDeckViewModel() {

    }

    public void reset(){
        cardsProperty.clear();
    }

    private static void updateObservableList(ObservableList<CardViewModel> observableList, Iterable<Card> modelList) {

        // Create a temporary list to hold the ViewModels that should be in the observableList
        ObservableList<CardViewModel> newViewModels = FXCollections.observableArrayList();

        // Populate the temporary list with the updated ViewModels
        if (modelList != null) {
            for (Card model : modelList) {
                // Ensure the model has an ID for proper lookup
                if (model.getUniqueID() != null) {
                    CardViewModel vm = FlightBoardViewModel.getInstance().getAndUpdateViewModel(model);
                    newViewModels.add(vm);
                }
            }
        }

        observableList.setAll(newViewModels);
    }

    public ListProperty<CardViewModel> cardsProperty() {
        return cardsProperty;
    }

    public void setCardsProperty(ListProperty<CardViewModel> property){
        this.cardsProperty.set(property);
    }

    @Override
    public void updateFromModel(SmallDeck model) {
       if(model.getCards()!=null) updateObservableList(cardsProperty, model.getCards());
    }
}

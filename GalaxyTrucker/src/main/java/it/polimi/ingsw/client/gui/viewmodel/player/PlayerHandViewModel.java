package it.polimi.ingsw.client.gui.viewmodel.player;

import it.polimi.ingsw.client.gui.ViewModelUpdatableFromPOJO;
import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.client.gui.viewmodel.components.ShipComponentViewModel;
import it.polimi.ingsw.client.gui.viewmodel.deck.SmallDeckViewModel;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.model.Player.PlayerHand;
import it.polimi.ingsw.model.components.ShipComponent;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;


public class PlayerHandViewModel implements ViewModelUpdatableFromPOJO<PlayerHand> {

    private final ObjectProperty<ShipComponentViewModel> currentTile = new SimpleObjectProperty<>();
    private final ObjectProperty<SmallDeckViewModel> watchedSmallDeck = new SimpleObjectProperty<>();

/*================================CONSTRUCTORS AREA==================================*/
    public PlayerHandViewModel() {
        // Properties will be populated via updateFromModel.
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public ObjectProperty<ShipComponentViewModel> currentTileProperty() {
        return currentTile;
    }

    public ObjectProperty<SmallDeckViewModel> watchedSmallDeckProperty() {
        return watchedSmallDeck;
    }

    public void updateTilesRegistry(PlayerHand playerHand) {
        if (playerHand.getCurrentTile().isPresent()) {
            ShipComponent currentTile = playerHand.getCurrentTile().get();
            ComponentPoolViewModel.getInstance().addToCache(currentTile);
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(PlayerHand model) {
        if (model.getCurrentTile().isPresent()) {
            ShipComponent modelTile = model.getCurrentTile().get();
            ShipComponentViewModel tileVm = ComponentPoolViewModel.getInstance().getViewModel(modelTile);
            currentTile.set(tileVm);
        } else {
            currentTile.set(null);
        }
        // Update watchedSmallDeck
        if (model.getWatchedSmallDeck().isPresent()) {
            SmallDeck modelDeck = model.getWatchedSmallDeck().get();
            SmallDeckViewModel deckVm = watchedSmallDeck.get();
            // Update the SmallDeckViewModel from its model.
            if (deckVm != null) deckVm.updateFromModel(modelDeck);
            watchedSmallDeck.set(deckVm);
        } else {
            // Clear the watched deck if none is present
            watchedSmallDeck.set(null);
        }
    }

}
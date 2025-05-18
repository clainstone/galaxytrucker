package it.polimi.ingsw.dto.dto.Player;

import it.polimi.ingsw.dto.dto.Deck.SmallDeckDTO;
import it.polimi.ingsw.model.Player.PlayerHand;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.Deck.SmallDeck;
import java.io.Serializable;

public class PlayerHandDTO implements Serializable {
    private ShipComponent currentTile;
    private SmallDeckDTO watchedSmallDeck;

    public PlayerHandDTO() {}

    public ShipComponent getCurrentTile() {
        return currentTile;
    }

    public void setCurrentTile(ShipComponent currentTile) {
        this.currentTile = currentTile;
    }

    public SmallDeckDTO getWatchedSmallDeck() {
        return watchedSmallDeck;
    }

    public void setWatchedSmallDeck(SmallDeckDTO watchedSmallDeck) {
        this.watchedSmallDeck = watchedSmallDeck;
    }

    public PlayerHand toEntity(){
        PlayerHand playerHand = new PlayerHand();
        playerHand.setCurrentTile(currentTile);
        if(watchedSmallDeck!=null)  playerHand.setWatchedSmallDeck(watchedSmallDeck.toEntity());
        return playerHand;
    }
}
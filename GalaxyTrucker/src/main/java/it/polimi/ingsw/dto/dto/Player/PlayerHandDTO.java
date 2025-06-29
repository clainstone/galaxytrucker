package it.polimi.ingsw.dto.dto.Player;

import it.polimi.ingsw.dto.dto.Deck.SmallDeckDTO;
import it.polimi.ingsw.model.Player.PlayerHand;
import it.polimi.ingsw.model.components.ShipComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;

public class PlayerHandDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private ShipComponent currentTile;
    private SmallDeckDTO watchedSmallDeck;

    private static final Logger logger = LogManager.getLogger(PlayerHandDTO.class);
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

    /**
     * creates a new instance of the playerHand, sets its curretTile, then if the small deck is not null then the references to the small deck
     * is set.
     * if the small decks is null then even the reference to the small decks will be null
     * @return the new instance created of the PlayerHand
     */
    public PlayerHand getEntity(){
        PlayerHand playerHand = new PlayerHand();
        playerHand.setCurrentTile(currentTile);
        if(watchedSmallDeck!=null)  playerHand.setWatchedSmallDeck(watchedSmallDeck.getEntity());
        else playerHand.setWatchedSmallDeck(null);
        return playerHand;
    }

    public PlayerHandDTO clone() throws CloneNotSupportedException {
       try {
           PlayerHandDTO playerHandDTO = (PlayerHandDTO) super.clone();
           playerHandDTO.currentTile = this.currentTile;
           if (this.watchedSmallDeck != null) playerHandDTO.watchedSmallDeck = this.watchedSmallDeck.clone();
           return playerHandDTO;
       }
       catch (CloneNotSupportedException e){
           logger.error("Error cloning PlayerHandDTO: " + e.getMessage());
           throw new RuntimeException();
       }
    }
}
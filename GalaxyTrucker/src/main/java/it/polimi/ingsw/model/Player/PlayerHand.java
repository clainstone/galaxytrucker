package it.polimi.ingsw.model.Player;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.Deck.SmallDeck;

import java.io.Serializable;
import java.util.Optional;

/**
 * This class describes the virtual hand of the player in the game during the building phase of the game
 * @author alessandro
 *
 */
@JsonIgnoreProperties(value = {"player"})

public class PlayerHand implements Serializable {
    private Optional<ShipComponent> currentTile;
    private transient Player player;
    private String playerName;
    private Optional<SmallDeck> watchedSmalldeck;
    /**
     * Used by jackson framework
     */
    public PlayerHand(){}

    /**
     * Class constructor
     * @param player reference to the player to be initialized
     */
    public PlayerHand(Player player){
        this.player = player;
    }
    /**
     * Method used to remove the current tile from the player's hand
     */
    public void removeCurrentTile(){
        currentTile=Optional.empty();
    }

    /**
     *
     * @param tile used to put the tile that the player has just collected in his hand
     */
    public void setCurrentTile(ShipComponent tile){
        currentTile=Optional.ofNullable(tile);
    }

    /**
     *
     * @return the option of the tile that the player is holding
     */
    public Optional<ShipComponent> getCurrentTile(){
        return currentTile;
    }


    public String getPlayerName() {
        return playerName;
    }

    public Optional<SmallDeck> getWatchedSmallDeck(){
        return watchedSmalldeck;
    }

    public void setWatchedSmallDeck(SmallDeck smalldeck){
        watchedSmalldeck=Optional.ofNullable(smalldeck);
    }
}

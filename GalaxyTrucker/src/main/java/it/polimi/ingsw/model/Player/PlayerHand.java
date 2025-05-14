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
     * Sets the current tile in the player's hand to the specified ship component.
     * If the provided tile is null, the current tile is set to an empty {@link Optional}.
     * @param tile the {@link ShipComponent} to set as the current tile; can be null
     */
    public void setCurrentTile(ShipComponent tile){
        currentTile=Optional.ofNullable(tile);
    }

    /**
     * Sets the watched small deck for the player hand to the specified {@link SmallDeck}.
     * If the provided small deck is null, the watched small deck is set to an empty {@link Optional}.
     * @param smalldeck the {@link SmallDeck} to set as the watched small deck; can be null
     */
    public void setWatchedSmallDeck(SmallDeck smalldeck){
        watchedSmalldeck=Optional.ofNullable(smalldeck);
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


}

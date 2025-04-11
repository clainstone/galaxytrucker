package it.polimi.ingsw.model.player;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.model.components.ShipComponent;

import java.util.Optional;

/**
 * This class describes the virtual hand of the player in the game during the building phase of the game
 * @author alessandro
 *
 */
@JsonIgnoreProperties(value = {"player"})

public class PlayerHand {
    private Optional<ShipComponent> currentTile;
    private Player player;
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
        currentTile=Optional.of(tile);
    }

    /**
     *
     * @return the option of the tile that the player is holding
     */
    public Optional<ShipComponent> getCurrentTile(){
        return currentTile;
    }
}

package it.polimi.ingsw.model.player;

import it.polimi.ingsw.model.components.ShipComponent;

import java.util.Optional;

/**
 * This class describes the virtual hand of the player in the game during the building phase of the game
 * @author alessandro
 *
 */
public class PlayerHand {
    private Optional<ShipComponent> currentTile;

    /**
     * Constructor
     */
    public PlayerHand(){
        currentTile=Optional.empty();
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
     * @return the tile that the player is holding
     */
    public ShipComponent getCurrentTile(){
        return currentTile.get();
    }
}

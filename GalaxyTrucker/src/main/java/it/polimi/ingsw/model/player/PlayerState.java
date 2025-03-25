package it.polimi.ingsw.model.player;

/**
 * Represents the state of the player during the game
 * @author alessandro
 */
public enum PlayerState {
    /**
     * the player is building the ship
     */
    BUILDING,
    /**
     * the player is ready to fly in the track
     */
    READYTOFLY,
    /**
     * the player is flying
     */
    FLYING
}

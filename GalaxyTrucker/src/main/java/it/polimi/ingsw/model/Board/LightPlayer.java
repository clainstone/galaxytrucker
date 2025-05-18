package it.polimi.ingsw.model.Board;

import java.io.Serializable;

/**
 * Represents a lightweight player in a game, storing the player's name and position in the flightRoute
 */
public class LightPlayer implements Serializable {
    private final String playerName;
    private int playerPosition;

    public LightPlayer(String playerName, int playerPosition) {
        this.playerName = playerName;
        this.playerPosition = playerPosition;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getPlayerPos() {
        return playerPosition;
    }

    public void setPlayerPos(int playerPosition) {
        this.playerPosition = playerPosition;
    }

}

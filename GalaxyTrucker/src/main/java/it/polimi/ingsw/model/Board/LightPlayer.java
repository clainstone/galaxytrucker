package it.polimi.ingsw.model.Board;

/**
 * Represents a lightweight player in a game, storing the player's name and position in the flightRoute
 */
public class LightPlayer {
    private final String playerName;
    private int playerPosition;

    public LightPlayer(String playerName, int playerPosition) {
        this.playerName = playerName;
        this.playerPosition = playerPosition;
    }

    public synchronized String getPlayerName() {
        return playerName;
    }

    public synchronized int getPlayerPos() {
        return playerPosition;
    }

    public synchronized void setPlayerPos(int playerPosition) {
        this.playerPosition = playerPosition;
    }
}

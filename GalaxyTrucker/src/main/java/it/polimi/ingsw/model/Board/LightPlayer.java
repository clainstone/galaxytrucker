package it.polimi.ingsw.model.Board;

import it.polimi.ingsw.model.DtoTransformingCloneable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a lightweight player in a game, storing the player's name and position in the flightRoute
 */
public class LightPlayer implements Serializable, DtoTransformingCloneable {

    @Serial
    private static final long serialVersionUID = 1L;
    private String playerName;
    private int playerPosition;

    private static final Logger logger = LogManager.getLogger(LightPlayer.class);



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

    @Override
    public LightPlayer clone() {
        try {
            LightPlayer clone = (LightPlayer) super.clone();
            clone.playerPosition = this.playerPosition;
            clone.playerName = playerName;
            return clone;
        } catch (CloneNotSupportedException e) {
            logger.error("LightPlayer clone not supported", e);
            throw new RuntimeException(e);
        }
    }


    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LightPlayer that = (LightPlayer) o;
        return Objects.equals(this.playerName, that.playerName);
    }



}

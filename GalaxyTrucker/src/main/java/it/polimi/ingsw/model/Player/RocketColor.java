package it.polimi.ingsw.model.Player;

import java.io.Serializable;

/**
 * Describes the color of the rocket assigned to a player
 * @author alessandro
 */
public enum RocketColor implements Serializable {
    GREEN,
    YELLOW,
    BLUE,
    RED;

    public String getName(){
        return this.toString().toLowerCase();
    }
}

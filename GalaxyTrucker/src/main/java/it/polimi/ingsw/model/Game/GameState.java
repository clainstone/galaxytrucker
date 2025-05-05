package it.polimi.ingsw.model.Game;

import java.io.Serializable;

public enum GameState implements Serializable {
    LOBBY,
    BUILDING,
    RUNNING,
    START,
    END
}

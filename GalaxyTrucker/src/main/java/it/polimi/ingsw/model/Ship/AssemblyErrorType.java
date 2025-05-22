package it.polimi.ingsw.model.Ship;

import java.io.Serializable;

public enum AssemblyErrorType implements Serializable {
    CONNECTOR_MISMATCH,
    SMOOTH_ADJACENT_CONNECTOR,
    ENGINE_WRONG_DIRECTION,
    ENGINE_BLOCKED,
    CANNON_BLOCKED,
    SHIP_FRAGMENTED,
    OUT_OF_BOUNDS
}

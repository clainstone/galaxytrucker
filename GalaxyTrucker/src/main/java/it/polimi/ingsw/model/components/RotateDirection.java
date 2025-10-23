package it.polimi.ingsw.model.components;

import java.io.Serializable;

/**
 * Represents the rotation direction of a ship component.
 *
 * @author Giosia Pacilli
 */
public enum RotateDirection implements Serializable {
    /**
     * Rotates the component 90 degrees clockwise (right turn).
     */
    CLOCKWISE,

    /**
     * Rotates the component 90 degrees counterclockwise (left turn).
     */
    COUNTERCLOCKWISE
}
package it.polimi.ingsw.utils;

import it.polimi.ingsw.model.components.Coordinates;

/**
 * The CoordinatesShifter class provides utility methods for shifting a set of coordinates
 * in four possible directions (up, down, left, right). Each method returns a new instance
 * of the Coordinates class, maintaining immutability of the original coordinates passed.
 */
public class CoordinatesShifter {


/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Shifts the given coordinates one step down by incrementing the y-coordinate by 1.
     *
     * @param coordinates the coordinates to be shifted downward
     * @return a new Coordinates object with the y-coordinate incremented by 1
     */
    public static Coordinates shiftDown(Coordinates coordinates) {
        return new Coordinates(coordinates.getX(), coordinates.getY() + 1);
    }

    /**
     * Shifts the given coordinates one step upward by decrementing the y-coordinate by 1.
     *
     * @param coordinates the coordinates to be shifted upward
     * @return a new Coordinates object with the y-coordinate decremented by 1
     */
    public static Coordinates shiftUp(Coordinates coordinates) {
        return new Coordinates(coordinates.getX(), coordinates.getY() - 1);
    }

    /**
     * Shifts the given coordinates one step to the left by decrementing the x-coordinate by 1.
     *
     * @param coordinates the coordinates to be shifted to the left
     * @return a new Coordinates object with the x-coordinate decremented by 1 while maintaining the same y-coordinate
     */
    public static Coordinates shiftLeft(Coordinates coordinates) {
        return new Coordinates(coordinates.getX() - 1, coordinates.getY());
    }

    /**
     * Shifts the given coordinates one step to the right by incrementing the x-coordinate by 1.
     *
     * @param coordinates the coordinates to be shifted to the right
     * @return a new Coordinates object with the x-coordinate incremented by 1 while maintaining the same y-coordinate
     */
    public static Coordinates shiftRight(Coordinates coordinates) {
        return new Coordinates(coordinates.getX() + 1, coordinates.getY());
    }
}

package it.polimi.ingsw.exceptions;

/**
 * Utility exception for invalid index inputting.
 * It is best used alongside IndexOutOfBounds, as it is launched in similar circumstances, but this exception is checked.
 */
public class InvalidIndexException extends Exception {
/*================================CONSTRUCTORS AREA==================================*/
    public InvalidIndexException(String message) {
        super(message);
    }
}

package it.polimi.ingsw.exceptions;

/**
 * Thrown every time the caller tries to insert an invalid input. The valid inputs are decided by the developer, and are
 * not strictly embedded in the targeted field.
 */
public class InvalidInputException extends Exception {
/*================================CONSTRUCTORS AREA==================================*/
    public InvalidInputException(String message) {
        super(message);
    }
}

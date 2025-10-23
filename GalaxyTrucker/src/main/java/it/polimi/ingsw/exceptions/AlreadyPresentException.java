package it.polimi.ingsw.exceptions;

/**
 * JAVADOC CHECKED(temp note)
 * This exception is thrown every time the caller tries to add an Object to a collection that already contains it
 */
public class AlreadyPresentException extends Exception {
/*================================CONSTRUCTORS AREA==================================*/
    public AlreadyPresentException(String message) {
        super(message);
    }
}
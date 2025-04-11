package it.polimi.ingsw.exceptions;

/**
 * JAVADOC CHECKED(temp note)
 * This exception is thrown every time the caller tries to connect an already connected AlienModule to a Cabin or tries
 * to connect an already connected Cabin to an AlienModule.
 */
public class AlreadyPresentException extends RuntimeException {
    public AlreadyPresentException(String message) {
        super(message);
    }
}
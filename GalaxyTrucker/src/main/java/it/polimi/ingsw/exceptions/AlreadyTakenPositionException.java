package it.polimi.ingsw.exceptions;

/**
 * JAVADOC CHECKED(temp note)
 * This exception is thrown every time the caller tries to choose a starting position that was already taken by another
 * player on the FlightRoute.
 */
public class AlreadyTakenPositionException extends Exception {
/*================================CONSTRUCTORS AREA==================================*/
    public AlreadyTakenPositionException(String message) {
        super(message);
    }
}
package it.polimi.ingsw.exceptions;

/**
 * JAVADOC CHECKED(temp note)
 * This exception is thrown every time the caller is trying to access to an adjacent component of a component that is
 * placed on the physical side of the ShipGrid, it has nothing to do with OUT_OF_BOUNDS AssemblyError
 *
 * @author Alessandro Palliccia
 */
public class OutOfBoundException extends Exception {
/*================================CONSTRUCTORS AREA==================================*/
    public OutOfBoundException(String message) {
        super(message);
    }
}